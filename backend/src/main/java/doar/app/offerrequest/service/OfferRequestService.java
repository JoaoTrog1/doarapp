package doar.app.offerrequest.service;

import doar.app.offer.domain.OfferRepository;
import doar.app.offerrequest.api.OfferRequestMapper;
import doar.app.offerrequest.api.dto.OfferRequestDTO;
import doar.app.offerrequest.domain.OfferRequest;
import doar.app.offer.domain.Offer;
import doar.app.offer.domain.OfferStatus;
import doar.app.offerrequest.domain.OfferRequestRepository;
import doar.app.shared.dto.NotificationPayload;
import doar.app.shared.exception.ResourceNotFoundException;
import doar.app.shared.notification.NotificationService;
import doar.app.user.domain.User;
import doar.app.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class OfferRequestService {

    private final OfferRequestRepository offerRequestRepository;
    private final UserRepository userRepository;
    private final OfferRepository offerRepository;
    private final OfferRequestMapper offerRequestMapper;
    private final NotificationService notificationService;

    @Transactional
    public OfferRequestDTO create(
            UUID offerId,
            UUID requesterId
    ) {
        User requester = userRepository.getReferenceById(requesterId);
        Offer offer = offerRepository.findById(offerId).orElseThrow(
                () -> new ResourceNotFoundException("Offer not found.")
        );
        if(offer.getOwner().equals(requester)) {
            throw new IllegalStateException("The requester is the same user as the owner.");
        }
        if (offerRequestRepository.existsByOfferAndRequester(offer, requester)) {
            throw new IllegalStateException("User already has an active request for this offer.");
        }
        OfferRequest request = OfferRequest.create(
                offer,
                requester
        );
        offer.addRequest(request);

        notificationService.sendNotificationToUser(offer.getOwner().getId(),
                NotificationPayload.builder()
                        .body("Você recebeu uma nova solicitação  para " + offer.getName())
                        .title("Nova solicitação")
                        .type("OFFER_REQUEST")
                        .build()
        );
        return offerRequestMapper.toDto(offerRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public Page<OfferRequestDTO> findAllRequestsForUserOffers(UUID userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id");
        }
        Page<OfferRequest> requestsPage = offerRequestRepository.findByOfferOwnerId(userId, pageable);
        return requestsPage.map(offerRequestMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<OfferRequestDTO> findAllRequestsMadeByUser(UUID userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id");
        }
        Page<OfferRequest> requestsPage = offerRequestRepository.findByRequesterId(userId, pageable);
        return requestsPage.map(offerRequestMapper::toDto);
    }

    @Transactional
    public void accept(
            UUID offerId,
            UUID requestId,
            UUID ownerId
    ) {
        Offer offer = offerRepository.findByIdAndOwnerId(offerId, ownerId).orElseThrow(
                () -> new ResourceNotFoundException("Offer not found.")
        );
        OfferRequest request = offerRequestRepository.findByIdAndOffer(requestId, offer).orElseThrow(
                () -> new ResourceNotFoundException("Offer request not found.")
        );
        notificationService.sendNotificationToUser(request.getRequester().getId(),
                NotificationPayload.builder()
                        .body("Sua solicitação para " + offer.getName() + " foi aceita.")
                        .title("Sua solicitação foi aceita")
                        .type("OFFER_REQUEST")
                        .data(Map.of(
                                "offerId", offer.getId().toString(),
                                "offerName", offer.getName(),
                                "requestId", requestId.toString()
                        ))
                        .build()
        );
        request.accept();
    }

    @Transactional
    public void reject(
            UUID offerId,
            UUID requestId,
            UUID ownerId
    ) {
        Offer offer = offerRepository.findByIdAndOwnerId(offerId, ownerId).orElseThrow(
                () -> new ResourceNotFoundException("Offer not found.")
        );
        OfferRequest request = offerRequestRepository.findByIdAndOffer(requestId, offer).orElseThrow(
                () -> new ResourceNotFoundException("Offer request not found.")
        );
        notificationService.sendNotificationToUser(request.getRequester().getId(),
                NotificationPayload.builder()
                        .body("Sua solicitação para " + offer.getName() + " foi rejeitada.")
                        .title("Sua solicitação foi rejeitada")
                        .type("OFFER_REQUEST")
                        .data(Map.of(
                                "offerId", offer.getId().toString(),
                                "offerName", offer.getName(),
                                "requestId", requestId.toString()
                        ))
                        .build()
        );
        request.reject();
    }

    @Transactional
    public void cancel(
            UUID requestId,
            UUID requesterId
    ) {
        User requester = userRepository.findById(requesterId).orElseThrow(
                () -> new ResourceNotFoundException("User not found.")
        );
        OfferRequest request = offerRequestRepository.findByIdAndRequester(requestId, requester).orElseThrow(
                () -> new ResourceNotFoundException("Offer request not found.")
        );
        Offer offer = request.getOffer();
        notificationService.sendNotificationToUser(offer.getOwner().getId(),
                NotificationPayload.builder()
                        .body("A solicitação para " + offer.getName() + " foi cancelada.")
                        .title("Solicitação cancelada")
                        .type("OFFER_REQUEST")
                        .build()
        );
        offerRequestRepository.delete(request);
    }
}
