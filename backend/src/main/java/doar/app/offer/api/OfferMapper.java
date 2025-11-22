package doar.app.offer.api;

import doar.app.image.api.dto.SummaryImageDTO;
import doar.app.offer.api.dto.BasicOfferDTO;
import doar.app.offer.api.dto.OfferDTO;
import doar.app.offer.api.dto.SummaryOfferDTO;
import doar.app.offer.api.dto.UpdateOfferDTO;
import doar.app.offer.domain.Offer;
import doar.app.offer.service.OfferWithDistanceProjection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface OfferMapper {

    @Mapping(target = "distanceKm", expression = "java(projection.getDistance() / 1000.0)")
    @Mapping(target = "images", source = "images")
    BasicOfferDTO toSBasicDto(OfferWithDistanceProjection projection, List<SummaryImageDTO> images);

    SummaryOfferDTO toSummaryDto(OfferWithDistanceProjection projection);

    @Mapping(target = "latitude", expression = "java(offer.getLocation().getY())")
    @Mapping(target = "longitude", expression = "java(offer.getLocation().getX())")
    @Mapping(target = "images", source = "images")
    OfferDTO toDto(Offer offer, List<SummaryImageDTO> images);
}
