package doar.app.offer.domain;

import doar.app.offer.api.dto.UpdateOfferDTO;
import doar.app.offerrequest.domain.OfferRequest;
import doar.app.image.domain.Image;
import doar.app.shared.exception.ImagesExceededException;
import doar.app.user.domain.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.*;

@Getter
@Entity
@Table(name = "tb_offer")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id")
public class Offer {

    public static final int MAX_IMAGES = 4;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(columnDefinition = "geography(Point, 4326)")
    private Point location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OfferCategory offerCategory;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OfferStatus offerStatus;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @OneToMany(mappedBy = "offer", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<OfferRequest> requests = new LinkedHashSet<>();

    @OneToMany(mappedBy = "offer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Image> images = new ArrayList<>();

    private Offer(String name, String description, Point location, OfferCategory offerCategory, User owner) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be null or blank.");
        }
        if (location == null) {
            throw new IllegalArgumentException("Location cannot be null.");
        }
        if (owner == null) {
            throw new IllegalArgumentException("Owner cannot be null.");
        }

        this.name = name;
        this.description = description;
        this.location = location;
        this.offerCategory = offerCategory;
        this.owner = owner;
        this.offerStatus = OfferStatus.ACTIVE;
        createdAt = Instant.now();
    }

    public static Offer create(String name, String description, Point location, OfferCategory category, User owner) {
        return new Offer(name, description, location, category, owner);
    }

    public void updateInfo(UpdateOfferDTO dto) {
        if (StringUtils.hasText(dto.name())) {
            this.name = dto.name();
        }

        if (StringUtils.hasText(dto.description())) {
            this.description = dto.description();
        }

        if (dto.offerCategory() != null) {
            this.offerCategory = dto.offerCategory();
        }

        if (dto.latitude() != null && dto.longitude() != null) {
            GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
            this.location = geometryFactory.createPoint(new Coordinate(dto.longitude(), dto.latitude()));
        }
    }

    public void addRequest(OfferRequest request) {
        if (this.offerStatus != OfferStatus.ACTIVE) {
            throw new IllegalStateException("Cannot add requests to a non-active offer.");
        }
        if (this.getOwner().equals(request.getRequester())) {
            throw new IllegalStateException("The offer owner cannot claim it.");
        }
        if (this.getOfferStatus() != OfferStatus.ACTIVE) {
            throw new IllegalStateException("Offer is not active.");
        }
        this.requests.add(request);
    }

    public void complete(){
        for(OfferRequest request : requests){
            request.reject();
        }
        offerStatus = OfferStatus.COMPLETED;
    }

    public void reactivate(){
        offerStatus = OfferStatus.ACTIVE;
    }

    public void addImage(String fileName) {
        if (this.images.size() >= MAX_IMAGES) {
            throw new ImagesExceededException("Cannot add more than " + MAX_IMAGES + " images to a offer.");
        }

        Image newImage = Image.createImageFor(fileName, this);
        this.images.add(newImage);
    }

    public void removeImage(UUID imageId) {
        this.images.removeIf(image -> image.getId().equals(imageId));
    }

}
