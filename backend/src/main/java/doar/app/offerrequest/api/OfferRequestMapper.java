package doar.app.offerrequest.api;

import doar.app.offer.api.OfferMapper;
import doar.app.offerrequest.api.dto.OfferRequestDTO;
import doar.app.offerrequest.domain.OfferRequest;
import doar.app.user.api.UserMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = { UserMapper.class, OfferMapper.class }
)
public interface OfferRequestMapper {
    @Mapping(source = "offer.owner", target = "owner")
    OfferRequestDTO toDto(OfferRequest offerRequest);
}
