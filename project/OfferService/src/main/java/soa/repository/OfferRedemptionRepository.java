package soa.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import soa.model.OfferRedemption;

public interface OfferRedemptionRepository extends JpaRepository<OfferRedemption, Long> {

    OfferRedemption findByOrderId(Long orderId);

    long countByOfferIdAndUserId(Long offerId, Long userId);

    List<OfferRedemption> findByUserId(Long userId);
}
