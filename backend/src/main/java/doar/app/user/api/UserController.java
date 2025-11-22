package doar.app.user.api;

import doar.app.shared.dto.ApiResponseDTO;
import doar.app.shared.security.UserDetailsImp;
import doar.app.shared.swagger.ApiCreateOperation;
import doar.app.shared.swagger.ApiDeleteOperation;
import doar.app.shared.swagger.ApiGetOperation;
import doar.app.shared.swagger.ApiUpdateOperation;
import doar.app.user.api.dto.*;
import doar.app.user.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController @RequiredArgsConstructor
@RequestMapping("/users")
@Tag(name = "Users", description = "User operations")
public class UserController {

    private final UserService userService;

    @ApiCreateOperation(
            summary = "Create a new user",
            description = "The name and username fields are unique."
    )
    @PostMapping
    public ResponseEntity<ApiResponseDTO<UserDTO>> create(
            @RequestBody @Valid CreateUserDTO dto
    ) {
        UserDTO createdUser = userService.create(dto);
        return ApiResponseDTO.created(createdUser, "User created successfully!");
    }

    @ApiGetOperation(
            summary = "Get user by id",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/{id:[0-9a-fA-F-]{36}}")
    public ResponseEntity<ApiResponseDTO<UserDTO>> getById(
            @PathVariable UUID id
    ) {
        UserDTO user = userService.findById(id);
        return ApiResponseDTO.ok(user, "User found successfully!");
    }

    @ApiGetOperation(
            summary = "Get all users",
            description = "Endpoint accessible only by MODERATOR or ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping
    public ResponseEntity<ApiResponseDTO<Page<UserDTO>>> getAll(
            @RequestParam(value = "q", defaultValue = "") String q,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<UserDTO> usersPage = userService.findAll(q, pageable);
        return ApiResponseDTO.ok(usersPage, "Users retrieved successfully!");
    }

    @ApiUpdateOperation(
            summary = "Update a user",
            description = "The name and username fields are unique.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PatchMapping("/{id:[0-9a-fA-F-]{36}}")
    public ResponseEntity<ApiResponseDTO<UserDTO>> update(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateUserDTO dto
    ) {
        UserDTO updatedUser = userService.update(id, dto);
        return ApiResponseDTO.ok(updatedUser, "User updated successfully!");
    }

    @ApiDeleteOperation(
            summary = "Delete a user",
            description = "This is a soft delete",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @DeleteMapping("/{id:[0-9a-fA-F-]{36}}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        userService.delete(id);
    }


    @ApiGetOperation(
            summary = "Get current user profile",
            description = "Retrieves the profile information of the currently authenticated user.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/me")
    public ResponseEntity<ApiResponseDTO<UserDTO>> getMe(
            @AuthenticationPrincipal UserDetailsImp principal
    ) {
        UserDTO user = userService.findById(principal.getId());
        return ApiResponseDTO.ok(user, "Profile retrieved successfully!");
    }

    @ApiUpdateOperation(
            summary = "Update current user profile",
            description = "Updates the profile information of the currently authenticated user.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PatchMapping("/me")
    public ResponseEntity<ApiResponseDTO<UserDTO>> updateMe(
            @AuthenticationPrincipal UserDetailsImp principal,
            @RequestBody @Valid UpdateUserDTO dto
    ) {
        UserDTO updatedUser = userService.update(principal.getId(), dto);
        return ApiResponseDTO.ok(updatedUser, "Profile updated successfully!");
    }

    @ApiUpdateOperation(
            summary = "Changes the username of the authenticated user.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PatchMapping("/me/change-username")
    public ResponseEntity<ApiResponseDTO<Void>> changeUsername(
            @AuthenticationPrincipal UserDetailsImp principal,
            @RequestBody @Valid ChangeUsernameRequestDTO dto
    ) {
        userService.changeUsername(principal.getId(), dto.username());
        return ApiResponseDTO.ok(null, "Username changed successfully.");
    }

    @ApiUpdateOperation(
            summary = "Requests an email change for the authenticated user.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PatchMapping("/me/request-email-change")
    public ResponseEntity<ApiResponseDTO<Void>> requestEmailChange(
            @AuthenticationPrincipal UserDetailsImp principal,
            @RequestBody @Valid ChangeEmailRequestDTO dto
    ) {
        userService.requestEmailChange(principal.getId(), dto.email());
        return ApiResponseDTO.ok(null, "Email change requested. A confirmation code has been sent to the new address.");
    }

    @ApiUpdateOperation(
            summary = "Confirms the email change using a verification code.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping("/me/confirm-email-change")
    public ResponseEntity<ApiResponseDTO<Void>> confirmEmailChange(
            @AuthenticationPrincipal UserDetailsImp principal,
            @RequestBody @Valid ConfirmEmailChangeRequestDTO dto
    ) {
        userService.confirmEmailChange(principal.getId(), dto.code());
        return ApiResponseDTO.ok(null, "Email changed successfully!");
    }

    @ApiUpdateOperation(
            summary = "Requests the deletion of the authenticated user's account.",
            description = "Account deletion is scheduled for 7 days after the request.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping("/me/request-deletion")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ResponseEntity<ApiResponseDTO<Void>> requestDeletion(
            @AuthenticationPrincipal UserDetailsImp principal
    ) {
        userService.requestAccountDeletion(principal.getId());
        return ApiResponseDTO.ok(null, "Account deletion requested. Your account will be deleted in 7 days.");
    }

    @ApiUpdateOperation(
            summary = "Cancels a pending deletion request for the authenticated user's account.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping("/me/cancel-deletion")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<ApiResponseDTO<Void>> cancelDeletion(
            @AuthenticationPrincipal UserDetailsImp principal
    ) {
        userService.cancelAccountDeletion(principal.getId());
        return ApiResponseDTO.ok(null, "Account deletion request cancelled successfully.");
    }

}
