package doar.app.image.service;

import doar.app.image.api.dto.SummaryImageDTO;
import doar.app.image.domain.Image;
import org.mapstruct.Mapper;
import org.springframework.beans.factory.annotation.Value;


@Mapper(componentModel = "spring")
public abstract class ImageMapper {

    @Value("${app.image-base-url}")
    private String imageBaseUrl;

    public SummaryImageDTO toSummaryDto(Image image) {
        if (image == null) {
            return null;
        }

        String imageUrl = imageBaseUrl + image.getFileName();

        return new SummaryImageDTO(image.getId(), imageUrl);
    }
}



