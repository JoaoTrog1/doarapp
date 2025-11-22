package doar.app.offerrequest.domain;

import doar.app.message.domain.Message;
import doar.app.offer.domain.Offer;
import doar.app.user.domain.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Entity
@Table(name = "tb_offer_request")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id")
public class OfferRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(name = "requested_at", nullable = false, updatable = false)
    private Instant requestedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OfferRequestStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id")
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offer_id")
    private Offer offer;

    @OneToMany(
            mappedBy = "offerRequest",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @OrderBy("sentAt ASC")
    private List<Message> messages = new ArrayList<>();


    private OfferRequest(Offer offer, User requester) {
        if (offer == null) {
            throw new IllegalArgumentException("Offer cannot be null.");
        }
        if (requester == null) {
            throw new IllegalArgumentException("Requester cannot be null.");
        }

        this.offer = offer;
        this.requester = requester;
        requestedAt = Instant.now();
        status = OfferRequestStatus.ACTIVE;
    }

    public static OfferRequest create(Offer offer, User requester) {
        return new OfferRequest(offer, requester);
    }

    public void accept(){
        offer.complete();
        status = OfferRequestStatus.ACCEPTED;
    }

    public void reject(){
        offer.reactivate();
        status = OfferRequestStatus.REJECTED;
    }

    public void cancel(){
        status = OfferRequestStatus.CANCELED;
    }

    public void reactivate(){
        offer.complete();
        status = OfferRequestStatus.ACTIVE;
    }

    public void addMessage(String content, User sender) {
        if (!this.status.equals(OfferRequestStatus.ACTIVE) && !this.status.equals(OfferRequestStatus.ACCEPTED)) {
            throw new IllegalStateException("Cannot add messages to a non-active request.");
        }

        Message newMessage = Message.create(content, this, sender);
        this.messages.add(newMessage);
    }

}
