package doar.app.offer.service;

import doar.app.image.domain.Image;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface OfferWithDistanceProjection {
    UUID getId();
    String getName();
    String getDescription();

    String getOfferCategory();
    String getOfferStatus();

    Double getDistance();

    Set<Image> getImages();
}
