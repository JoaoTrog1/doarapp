package doar.app.offer.api.dto;

import doar.app.offer.domain.OfferCategory;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateOfferDTO(

        @NotBlank(message = "O nome não pode ser vazio.")
        @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
        String name,

        @NotBlank(message = "A descrição não pode ser vazia.")
        @Size(max = 1000, message = "A descrição não pode ter mais de 1000 caracteres.")
        String description,

        @NotNull(message = "A latitude é obrigatória.")
        @DecimalMin(value = "-90.0", message = "A latitude deve ser no mínimo -90.")
        @DecimalMax(value = "90.0", message = "A latitude deve ser no máximo 90.")
        Double latitude,

        @NotNull(message = "A longitude é obrigatória.")
        @DecimalMin(value = "-180.0", message = "A longitude deve ser no mínimo -180.")
        @DecimalMax(value = "180.0", message = "A longitude deve ser no máximo 180.")
        Double longitude,

        @NotNull(message = "A categoria da contribuição é obrigatória.")
        OfferCategory offerCategory
) {
}