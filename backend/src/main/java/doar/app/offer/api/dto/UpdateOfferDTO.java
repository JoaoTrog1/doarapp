package doar.app.offer.api.dto;

import doar.app.offer.domain.OfferCategory;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.UUID;

public record UpdateOfferDTO(

        @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
        String name,

        @Size(max = 1000, message = "A descrição não pode ter mais de 1000 caracteres.")
        String description,

        @DecimalMin(value = "-90.0", message = "A latitude deve ser no mínimo -90.")
        @DecimalMax(value = "90.0", message = "A latitude deve ser no máximo 90.")
        Double latitude,

        @DecimalMin(value = "-180.0", message = "A longitude deve ser no mínimo -180.")
        @DecimalMax(value = "180.0", message = "A longitude deve ser no máximo 180.")
        Double longitude,

        OfferCategory offerCategory,

        List<UUID> deletedImageIds
) {
}