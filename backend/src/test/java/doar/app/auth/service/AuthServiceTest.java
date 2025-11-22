package doar.app.auth.service;

import doar.app.auth.api.dto.LoginRequestDTO;
import doar.app.auth.api.dto.LoginResponseDTO;
import doar.app.shared.security.UserDetailsImp;
import doar.app.shared.token.TokenPair;
import doar.app.shared.token.TokenService;
import doar.app.user.api.dto.CreateUserDTO;
import doar.app.user.domain.User;
import doar.app.user.domain.UserRepository;
import doar.app.user.domain.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private TokenService tokenService;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    //@Mock
    //private List<PreLoginValidator> preLoginValidators;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

//    @Nested
//    @DisplayName("Tests for the method: login()")
//     class LoginTests {
//        @Test
//        @DisplayName("Should login successfully and return a pair of tokens")
//        void login_whenCredentialsAreValid_shouldReturnTokenPair() {
//            var loginRequest = new LoginRequestDTO("user@test.com", "password123", "push-token-xyz", "device-id", "so");
//            var createUserDTO = new CreateUserDTO("Test User", "user@test.com", "testuser", "password123", LocalDate.now() );
//            var user = User.create(createUserDTO, "hashedPassword");
//            var userDetails = new UserDetailsImp(user);
//            var authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
//            var tokenPair = new TokenPair("access-token", "refresh-token");
//            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
//            when(tokenService.generateTokenPair(userDetails)).thenReturn(tokenPair);
//            doNothing().when(eventPublisher).publishEvent(any(UserLoginEvent.class));
//            LoginResponseDTO response = authService.login(loginRequest);
//            assertThat(response).isNotNull();
//            assertThat(response.accessToken()).isEqualTo("access-token");
//            assertThat(response.refreshToken()).isEqualTo("refresh-token");
//            assertThat(response.role()).isEqualTo(UserRole.USER);
//            verify(authenticationManager, times(1)).authenticate(any());
//            verify(tokenService, times(1)).generateTokenPair(userDetails);
//            verify(eventPublisher, times(1)).publishEvent(any(UserLoginEvent.class));
//        }

    //        @Test
//        @DisplayName("Should throw BadCredentials when credentials are invalid")
//        void login_whenCredentialsAreInvalid_shouldThrowException() {
//            var loginRequest = new LoginRequestDTO("user@test.com", "password123", "push-token-xyz", "device-id", "so");
//            when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Credenciais inválidas"));
//            assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));
//            verify(tokenService, never()).generateTokenPair(any());
//        }

//    }



}