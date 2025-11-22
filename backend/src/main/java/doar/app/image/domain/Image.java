package doar.app.image.domain;

import doar.app.offer.domain.Offer;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity @Table(name = "tb_image")
@EqualsAndHashCode(of = "id")
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String fileName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offer_id", nullable = false)
    private Offer offer;

    public static Image createImageFor(String fileName, Offer offer) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name cannot be blank.");
        }
        if (offer == null) {
            throw new IllegalArgumentException("Offer cannot be null.");
        }
        Image newImage = new Image();
        newImage.fileName = fileName;
        newImage.offer = offer;
        return newImage;
    }

}
