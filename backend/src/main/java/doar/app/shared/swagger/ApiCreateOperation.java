package doar.app.shared.swagger;

import doar.app.shared.dto.ApiResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Operation
@ApiResponses(value = {
        @ApiResponse(
                responseCode = "201",
                description = "Resource create successfully",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))
        ),
        @ApiResponse(
                responseCode = "400",
                description = "Invalid data provided",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))
        ),
        @ApiResponse(
                responseCode = "409",
                description = "Conflict: This data already exists",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))
        )
})
public @interface ApiCreateOperation {
    @AliasFor(annotation = Operation.class, attribute = "summary")
    String summary();

    @AliasFor(annotation = Operation.class, attribute = "description")
    String description() default "";

    @AliasFor(annotation = Operation.class, attribute = "security")
    SecurityRequirement[] security() default {};
}
