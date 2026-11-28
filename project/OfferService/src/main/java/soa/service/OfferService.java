package soa.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import soa.model.Offer;
import soa.model.OfferRedemption;
import soa.repository.OfferRedemptionRepository;
import soa.repository.OfferRepository;

@Service
public class OfferService {

    OfferRepository OR;
    OfferRedemptionRepository RR;
    TransactionTemplate TX;

    public OfferService(OfferRepository OR, OfferRedemptionRepository RR, PlatformTransactionManager TM)
    {
        this.OR = OR;
        this.RR = RR;
        this.TX = new TransactionTemplate(TM);
    }

    // ===================== ADMIN: MANAGE OFFERS =====================

    public Object createOffer(Offer offer)
    {
        Map<String, Object> response = new HashMap<>();
        try
        {
            String error = checkOfferFields(offer);
            if (error != null)
                return error(response, 400, error);

            offer.setCode(offer.getCode().trim().toUpperCase());
            if (OR.existsByCode(offer.getCode()))
                return error(response, 409, "Offer code already exists");

            offer.setId(null);
            offer.setUsedCount(0);   // counter is owned by the service only
            Offer saved = OR.save(offer);

            response.put("code", 200);
            response.put("message", "Offer created successfully");
            response.put("offer", saved);
        }
        catch (Exception e)
        {
            return error(response, 500, e.getMessage());
        }
        return response;
    }

    public Object getAllOffers()
    {
        Map<String, Object> response = new HashMap<>();
        try
        {
            response.put("code", 200);
            response.put("offers", OR.findAll());
        }
        catch (Exception e)
        {
            return error(response, 500, e.getMessage());
        }
        return response;
    }

    public Object getOfferById(Long id)
    {
        Map<String, Object> response = new HashMap<>();
        try
        {
            Offer offer = OR.findById(id).orElse(null);
            if (offer == null)
                return error(response, 404, "Offer not found");
            response.put("code", 200);
            response.put("offer", offer);
        }
        catch (Exception e)
        {
            return error(response, 500, e.getMessage());
        }
        return response;
    }

    // Offers a customer can use right now (optionally for one restaurant)
    public Object getActiveOffers(Long restaurantId)
    {
        Map<String, Object> response = new HashMap<>();
        try
        {
            List<Offer> live = OR.findLiveOffers(LocalDateTime.now());
            if (restaurantId != null)
                live.removeIf(o -> o.getRestaurantId() != null && !o.getRestaurantId().equals(restaurantId));
            response.put("code", 200);
            response.put("count", live.size());
            response.put("offers", live);
        }
        catch (Exception e)
        {
            return error(response, 500, e.getMessage());
        }
        return response;
    }

    public Object updateOffer(Long id, Offer data)
    {
        Map<String, Object> response = new HashMap<>();
        try
        {
            Offer existing = OR.findById(id).orElse(null);
            if (existing == null)
                return error(response, 404, "Offer not found");

            String error = checkOfferFields(data);
            if (error != null)
                return error(response, 400, error);

            String newCode = data.getCode().trim().toUpperCase();
            if (!newCode.equals(existing.getCode()) && OR.existsByCode(newCode))
                return error(response, 409, "Offer code already exists");

            existing.setCode(newCode);
            existing.setFestivalName(data.getFestivalName());
            existing.setDescription(data.getDescription());
            existing.setDiscountType(data.getDiscountType().toUpperCase());
            existing.setDiscountValue(data.getDiscountValue());
            existing.setMaxDiscount(data.getMaxDiscount());
            existing.setMinOrderAmount(data.getMinOrderAmount());
            existing.setRestaurantId(data.getRestaurantId());
            existing.setStartDate(data.getStartDate());
            existing.setEndDate(data.getEndDate());
            existing.setUsageLimit(data.getUsageLimit());
            existing.setPerUserLimit(data.getPerUserLimit());
            existing.setActive(data.isActive());
            // usedCount is deliberately NOT copied: it can only change through apply

            response.put("code", 200);
            response.put("message", "Offer updated successfully");
            response.put("offer", OR.save(existing));
        }
        catch (Exception e)
        {
            return error(response, 500, e.getMessage());
        }
        return response;
    }

    // Kill switch: switches the offer off but keeps it and its redemption history
    public Object deactivateOffer(Long id)
    {
        Map<String, Object> response = new HashMap<>();
        try
        {
            Offer offer = OR.findById(id).orElse(null);
            if (offer == null)
                return error(response, 404, "Offer not found");
            offer.setActive(false);
            OR.save(offer);
            response.put("code", 200);
            response.put("message", "Offer deactivated successfully");
        }
        catch (Exception e)
        {
            return error(response, 500, e.getMessage());
        }
        return response;
    }

    // ===================== CUSTOMER: VALIDATE & APPLY =====================

    // Preview only: tells the customer the discount, consumes nothing
    public Object validateOffer(Map<String, Object> data)
    {
        Map<String, Object> response = new HashMap<>();
        try
        {
            String code = str(data.get("code"));
            Long userId = toLong(data.get("userId"));
            Long restaurantId = toLong(data.get("restaurantId"));
            Double orderAmount = toDouble(data.get("orderAmount"));

            if (code == null || orderAmount == null)
                return error(response, 400, "code and orderAmount are required");

            Offer offer = OR.findByCode(code.trim().toUpperCase());
            String reason = whyNotUsable(offer, userId, restaurantId, orderAmount);
            if (reason != null)
            {
                response.put("code", 400);
                response.put("valid", false);
                response.put("message", reason);
                return response;
            }

            double discount = calculateDiscount(offer, orderAmount);
            response.put("code", 200);
            response.put("valid", true);
            response.put("offerCode", offer.getCode());
            response.put("festivalName", offer.getFestivalName());
            response.put("orderAmount", orderAmount);
            response.put("discountAmount", discount);
            response.put("finalAmount", round(orderAmount - discount));
        }
        catch (Exception e)
        {
            return error(response, 500, e.getMessage());
        }
        return response;
    }

    /*
     * Applies an offer to an order. Safe under festival rush:
     *  1. Idempotent  - same orderId sent twice (retry / double-click / timeout)
     *                   returns the first result and never discounts twice.
     *  2. No overselling - usage is claimed with one atomic UPDATE.
     *  3. All-or-nothing - claiming the use and saving the redemption happen in
     *                   one transaction; if either fails, both roll back.
     */
    public Object applyOffer(Map<String, Object> data)
    {
        Map<String, Object> response = new HashMap<>();
        try
        {
            String code = str(data.get("code"));
            Long userId = toLong(data.get("userId"));
            Long orderId = toLong(data.get("orderId"));
            Long restaurantId = toLong(data.get("restaurantId"));
            Double orderAmount = toDouble(data.get("orderAmount"));

            if (code == null || userId == null || orderId == null || orderAmount == null)
                return error(response, 400, "code, userId, orderId and orderAmount are required");

            // 1. Idempotency: this order already got an offer
            OfferRedemption previous = RR.findByOrderId(orderId);
            if (previous != null)
                return alreadyApplied(previous, code);

            Offer offer = OR.findByCode(code.trim().toUpperCase());
            String reason = whyNotUsable(offer, userId, restaurantId, orderAmount);
            if (reason != null)
                return error(response, 400, reason);

            double discount = calculateDiscount(offer, orderAmount);

            OfferRedemption redemption;
            try
            {
                redemption = TX.execute(status -> {
                    // 2. Atomic claim - fails cleanly when the last coupon is gone
                    if (OR.claimOneUse(offer.getId()) == 0)
                    {
                        status.setRollbackOnly();
                        return null;
                    }
                    OfferRedemption r = new OfferRedemption();
                    r.setOfferId(offer.getId());
                    r.setCode(offer.getCode());
                    r.setUserId(userId);
                    r.setOrderId(orderId);
                    r.setOrderAmount(orderAmount);
                    r.setDiscountAmount(discount);
                    r.setFinalAmount(round(orderAmount - discount));
                    r.setRedeemedAt(LocalDateTime.now());
                    return RR.saveAndFlush(r);
                });
            }
            catch (DataIntegrityViolationException dup)
            {
                // Two identical requests raced; the other one won. Use count was rolled back.
                OfferRedemption winner = RR.findByOrderId(orderId);
                if (winner != null)
                    return alreadyApplied(winner, code);
                throw dup;
            }

            if (redemption == null)
                return error(response, 409, "Offer usage limit reached");

            response.put("code", 200);
            response.put("message", "Offer applied successfully");
            response.put("redemptionId", redemption.getId());
            response.put("orderId", orderId);
            response.put("offerCode", offer.getCode());
            response.put("orderAmount", orderAmount);
            response.put("discountAmount", redemption.getDiscountAmount());
            response.put("finalAmount", redemption.getFinalAmount());
        }
        catch (Exception e)
        {
            return error(response, 500, e.getMessage());
        }
        return response;
    }

    public Object getRedemptions(Long userId)
    {
        Map<String, Object> response = new HashMap<>();
        try
        {
            response.put("code", 200);
            response.put("redemptions", userId == null ? RR.findAll() : RR.findByUserId(userId));
        }
        catch (Exception e)
        {
            return error(response, 500, e.getMessage());
        }
        return response;
    }

    // ===================== HELPERS =====================

    String whyNotUsable(Offer offer, Long userId, Long restaurantId, double orderAmount)
    {
        LocalDateTime now = LocalDateTime.now();
        if (offer == null)
            return "Invalid offer code";
        if (!offer.isActive())
            return "Offer is not active";
        if (offer.getStartDate() != null && now.isBefore(offer.getStartDate()))
            return "Offer starts on " + offer.getStartDate();
        if (offer.getEndDate() != null && now.isAfter(offer.getEndDate()))
            return "Offer expired on " + offer.getEndDate();
        if (orderAmount <= 0)
            return "orderAmount must be greater than 0";
        if (orderAmount < offer.getMinOrderAmount())
            return "Minimum order amount for this offer is " + offer.getMinOrderAmount();
        if (offer.getRestaurantId() != null && !offer.getRestaurantId().equals(restaurantId))
            return "Offer is valid only for restaurant " + offer.getRestaurantId();
        if (offer.getUsageLimit() != null && offer.getUsedCount() >= offer.getUsageLimit())
            return "Offer usage limit reached";
        if (offer.getPerUserLimit() != null && userId != null
                && RR.countByOfferIdAndUserId(offer.getId(), userId) >= offer.getPerUserLimit())
            return "You have already used this offer the maximum number of times";
        return null;
    }

    double calculateDiscount(Offer offer, double orderAmount)
    {
        double discount;
        if ("PERCENTAGE".equalsIgnoreCase(offer.getDiscountType()))
        {
            discount = orderAmount * offer.getDiscountValue() / 100.0;
            if (offer.getMaxDiscount() != null && discount > offer.getMaxDiscount())
                discount = offer.getMaxDiscount();
        }
        else
        {
            discount = offer.getDiscountValue();
        }
        return round(Math.min(discount, orderAmount)); // never below zero to pay
    }

    String checkOfferFields(Offer o)
    {
        if (o.getCode() == null || o.getCode().isBlank())
            return "code is required";
        if (o.getDiscountType() == null)
            return "discountType is required (PERCENTAGE or FLAT)";
        String type = o.getDiscountType().toUpperCase();
        if (!type.equals("PERCENTAGE") && !type.equals("FLAT"))
            return "discountType must be PERCENTAGE or FLAT";
        o.setDiscountType(type);
        if (o.getDiscountValue() <= 0)
            return "discountValue must be greater than 0";
        if (type.equals("PERCENTAGE") && o.getDiscountValue() > 100)
            return "PERCENTAGE discountValue cannot exceed 100";
        if (o.getStartDate() == null || o.getEndDate() == null)
            return "startDate and endDate are required (format 2026-12-20T00:00:00)";
        if (o.getEndDate().isBefore(o.getStartDate()))
            return "endDate must be after startDate";
        if (o.getUsageLimit() != null && o.getUsageLimit() < 1)
            return "usageLimit must be at least 1 (or leave it out for unlimited)";
        if (o.getPerUserLimit() != null && o.getPerUserLimit() < 1)
            return "perUserLimit must be at least 1 (or leave it out for unlimited)";
        return null;
    }

    Map<String, Object> alreadyApplied(OfferRedemption r, String requestedCode)
    {
        Map<String, Object> response = new HashMap<>();
        boolean sameCode = r.getCode().equalsIgnoreCase(requestedCode.trim());
        response.put("code", sameCode ? 200 : 409);
        response.put("message", sameCode
                ? "Offer already applied to this order"
                : "Order already has offer " + r.getCode() + "; only one offer per order");
        response.put("redemptionId", r.getId());
        response.put("orderId", r.getOrderId());
        response.put("offerCode", r.getCode());
        response.put("orderAmount", r.getOrderAmount());
        response.put("discountAmount", r.getDiscountAmount());
        response.put("finalAmount", r.getFinalAmount());
        return response;
    }

    Map<String, Object> error(Map<String, Object> response, int code, String message)
    {
        response.put("code", code);
        response.put("message", message);
        return response;
    }

    static double round(double v)
    {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    static String str(Object o)
    {
        return o == null ? null : o.toString();
    }

    static Long toLong(Object o)
    {
        if (o == null || o.toString().isBlank()) return null;
        if (o instanceof Number n) return n.longValue();
        return Long.valueOf(o.toString().trim());
    }

    static Double toDouble(Object o)
    {
        if (o == null || o.toString().isBlank()) return null;
        if (o instanceof Number n) return n.doubleValue();
        return Double.valueOf(o.toString().trim());
    }
}
