package doar.app.offerrequest.domain;

import doar.app.offer.domain.Offer;
import doar.app.user.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface OfferRequestRepository extends JpaRepository<OfferRequest, UUID> {
    boolean existsByOfferAndRequester(Offer offer, User requester);
    Page<OfferRequest> findByOfferOwnerId(UUID ownerId, Pageable pageable);

    Page<OfferRequest> findByRequesterId(UUID requesterId, Pageable pageable);

    Optional<OfferRequest> findByIdAndOffer(UUID requestId, Offer offer);

    Optional<OfferRequest> findByIdAndRequester(UUID requestId, User requester);

    @Modifying
    @Query("UPDATE OfferRequest orq SET orq.requester.id = :newRequesterId WHERE orq.requester.id = :oldRequesterId")
    void transferRequester(@Param("oldRequesterId") UUID oldRequesterId, @Param("newRequesterId") UUID newRequesterId);
}
