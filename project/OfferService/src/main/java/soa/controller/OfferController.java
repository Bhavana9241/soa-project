package soa.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import soa.model.Offer;
import soa.service.OfferService;

/*
 * Paths are kept one level deep (api/xxx and api/xxx/{id}) so they work through
 * the existing generic GatewayController (/gateway/{service}/{operation}) with
 * no changes to the gateway project.
 */
@RestController
@RequestMapping("api")
public class OfferController {

    OfferService OS;

    public OfferController(OfferService OS)
    {
        this.OS = OS;
    }

    // ---------- Admin ----------

    @PostMapping("offers")
    public Object createOffer(@RequestBody Offer offer)
    {
        return OS.createOffer(offer);
    }

    @GetMapping("offers")
    public Object getAllOffers()
    {
        return OS.getAllOffers();
    }

    @GetMapping("offers/{id}")
    public Object getOfferById(@PathVariable Long id)
    {
        return OS.getOfferById(id);
    }

    @PutMapping("offers/{id}")
    public Object updateOffer(@PathVariable Long id, @RequestBody Offer offer)
    {
        return OS.updateOffer(id, offer);
    }

    @DeleteMapping("offers/{id}")
    public Object deactivateOffer(@PathVariable Long id)
    {
        return OS.deactivateOffer(id);
    }

    // ---------- Customer ----------

    @GetMapping("activeoffers")
    public Object getActiveOffers(@RequestParam(required = false) Long restaurantId)
    {
        return OS.getActiveOffers(restaurantId);
    }

    @PostMapping("validateoffer")
    public Object validateOffer(@RequestBody Map<String, Object> data)
    {
        return OS.validateOffer(data);
    }

    @PostMapping("applyoffer")
    public Object applyOffer(@RequestBody Map<String, Object> data)
    {
        return OS.applyOffer(data);
    }

    @GetMapping("redemptions")
    public Object getRedemptions(@RequestParam(required = false) Long userId)
    {
        return OS.getRedemptions(userId);
    }
}
