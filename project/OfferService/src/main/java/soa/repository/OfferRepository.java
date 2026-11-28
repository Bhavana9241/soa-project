package soa.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import soa.model.Offer;

public interface OfferRepository extends JpaRepository<Offer, Long> {

    Offer findByCode(String code);

    boolean existsByCode(String code);

    // Offers that are switched on, inside their festival window and not sold out
    @Query("SELECT o FROM Offer o WHERE o.active = true "
         + "AND o.startDate <= :now AND o.endDate >= :now "
         + "AND (o.usageLimit IS NULL OR o.usedCount < o.usageLimit) "
         + "ORDER BY o.endDate")
    List<Offer> findLiveOffers(@Param("now") LocalDateTime now);

    /*
     * Reliability: claims one use in a single atomic UPDATE.
     * When hundreds of festival orders hit the same coupon at once, the
     * database row lock guarantees usedCount never goes past usageLimit.
     * Returns 1 if a use was claimed, 0 if the offer is sold out.
     */
    @Modifying
    @Query("UPDATE Offer o SET o.usedCount = o.usedCount + 1 "
         + "WHERE o.id = :id AND (o.usageLimit IS NULL OR o.usedCount < o.usageLimit)")
    int claimOneUse(@Param("id") Long id);
}
