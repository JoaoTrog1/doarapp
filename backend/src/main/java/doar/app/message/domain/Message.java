package doar.app.message.domain;

import doar.app.offerrequest.domain.OfferRequest;
import doar.app.user.domain.User;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "tb_message")
public class Message {

    @Id
    @Column(nullable = false)
    private UUID id;

    @Column(nullable = false, length = 500)
    private String message;

    @CreationTimestamp
    @Column(nullable = false)
    private OffsetDateTime sentAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "offer_request_id", nullable = false)
    private OfferRequest offerRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    private Message(String messageContent, OfferRequest offerRequest, User sender) {
        if (messageContent == null || messageContent.isBlank()) {
            throw new IllegalArgumentException("Message content cannot be empty.");
        }
        if (messageContent.length() > 500) {
            throw new IllegalArgumentException("Message cannot exceed 500 characters.");
        }
        if (offerRequest == null) {
            throw new IllegalArgumentException("Message must belong to an OfferRequest.");
        }
        if (sender == null) {
            throw new IllegalArgumentException("Message must have an sender (User).");
        }

        this.id = UUID.randomUUID();
        this.message = messageContent;
        this.offerRequest = offerRequest;
        this.sender = sender;
        this.sentAt = OffsetDateTime.now();
    }

    public static Message create(String messageContent, OfferRequest offerRequest, User sender) {
        return new Message(messageContent, offerRequest, sender);
    }
}