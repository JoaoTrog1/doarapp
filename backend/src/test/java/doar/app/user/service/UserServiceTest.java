package doar.app.user.service;

import doar.app.shared.exception.DataAlreadyExistsException;
import doar.app.shared.exception.ResourceNotFoundException;
import doar.app.user.api.UserMapper;
import doar.app.user.api.dto.CreateUserDTO;
import doar.app.user.api.dto.UserDTO;
import doar.app.user.domain.User;
import doar.app.user.domain.UserCreatedEvent;
import doar.app.user.domain.UserRepository;
import doar.app.user.domain.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests for UserService")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private UserMapper userMapper;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private UserExistenceChecker userExistenceChecker;

    @InjectMocks
    private UserService userService;

    @Nested
    @DisplayName("Tests for the method: create()")
    class CreateUserTests {
        private CreateUserDTO createUserDTO;

        @BeforeEach
        void setUp() {
            createUserDTO = new CreateUserDTO(
                    "Name", "username", "password123", "email@email.com", LocalDate.of(1990, 1, 18)
            );
        }

        @Test
        @DisplayName("Should create user successfully and publish an event")
        void create_shouldSucceedAndPublishEvent_whenDataIsUnique() {
            User user = User.create(createUserDTO, "encodedPassword");
            UserDTO userDTO = new UserDTO(user);

            when(passwordEncoder.encode(createUserDTO.password())).thenReturn("encodedPassword");
            when(userRepository.saveAndFlush(any(User.class))).thenReturn(user);
            when(userMapper.toDto(any(User.class))).thenReturn(userDTO);
            doNothing().when(eventPublisher).publishEvent(any(UserCreatedEvent.class));

            UserDTO result = userService.create(createUserDTO);

            assertNotNull(result);
            assertEquals(createUserDTO.username(), result.username());
            assertEquals(createUserDTO.email(), result.email());

            verify(userRepository, times(1)).saveAndFlush(any(User.class));
            verify(eventPublisher, times(1)).publishEvent(any(UserCreatedEvent.class));
            verify(userRepository, never()).existsUserByEmail(anyString());
            verify(userRepository, never()).existsUserByUsername(anyString());
        }

        @Test
        @DisplayName("Should throw DataAlreadyExistsException when email already exists")
        void create_shouldThrowDataAlreadyExistsException_whenEmailAlreadyExists() {
            when(passwordEncoder.encode(createUserDTO.password())).thenReturn("encodedPassword");
            when(userRepository.saveAndFlush(any(User.class))).thenThrow(DataIntegrityViolationException.class);

            doThrow(new DataAlreadyExistsException("The email provided already exists.", "EMAIL_ALREADY_EXISTS"))
                    .when(userExistenceChecker).validateForCreation(createUserDTO);

            DataAlreadyExistsException exception = assertThrows(
                    DataAlreadyExistsException.class,
                    () -> userService.create(createUserDTO)
            );

            assertEquals("EMAIL_ALREADY_EXISTS", exception.getErrorCode());

            verify(userRepository, times(1)).saveAndFlush(any(User.class));
            verify(userExistenceChecker, times(1)).validateForCreation(createUserDTO);
            verify(userRepository, never()).existsUserByEmail(anyString());
            verify(userRepository, never()).existsUserByUsername(anyString());
            verify(eventPublisher, never()).publishEvent(any());
        }

        @Test
        @DisplayName("Should throw DataAlreadyExistsException when username already exists")
        void create_shouldThrowDataAlreadyExistsException_whenUsernameAlreadyExists() {
            when(passwordEncoder.encode(createUserDTO.password())).thenReturn("encodedPassword");
            when(userRepository.saveAndFlush(any(User.class))).thenThrow(DataIntegrityViolationException.class);

            doThrow(new DataAlreadyExistsException("The username provided already exists.", "USERNAME_ALREADY_EXISTS"))
                    .when(userExistenceChecker).validateForCreation(createUserDTO);

            DataAlreadyExistsException exception = assertThrows(
                    DataAlreadyExistsException.class,
                    () -> userService.create(createUserDTO)
            );

            assertEquals("USERNAME_ALREADY_EXISTS", exception.getErrorCode());

            verify(userRepository, times(1)).saveAndFlush(any(User.class));
            verify(userExistenceChecker, times(1)).validateForCreation(createUserDTO);
            verify(userRepository, never()).existsUserByEmail(anyString());
            verify(userRepository, never()).existsUserByUsername(anyString());
            verify(eventPublisher, never()).publishEvent(any());
        }
    }

    @Nested
    @DisplayName("Tests for the method: findById()")
    class FindByIdUserTests {
        @Test
        @DisplayName("Should return UserDTO when user exists")
        void findById_WhenUserExists_ShouldReturnUserDTO() {
            UUID userId = UUID.randomUUID();
            Instant now = Instant.now();
            LocalDate birthDate = LocalDate.of(1990, 5, 15);

            User mockUser = new User();
            ReflectionTestUtils.setField(mockUser, "id", userId);
            ReflectionTestUtils.setField(mockUser, "name", "João da Silva");
            ReflectionTestUtils.setField(mockUser, "username", "joao.silva");
            ReflectionTestUtils.setField(mockUser, "email", "joao@email.com");
            ReflectionTestUtils.setField(mockUser, "profilePicture", null);
            ReflectionTestUtils.setField(mockUser, "birthDate", birthDate);
            ReflectionTestUtils.setField(mockUser, "confirmedAccount", true);
            ReflectionTestUtils.setField(mockUser, "role", UserRole.USER);
            ReflectionTestUtils.setField(mockUser, "createdAt", now);
            ReflectionTestUtils.setField(mockUser, "deletedAt", null);

            UserDTO expectedDto = new UserDTO(
                    userId,
                    "João da Silva",
                    "joao.silva",
                    "joao@email.com",
                    null,
                    birthDate,
                    true,
                    UserRole.USER,
                    now,
                    null
            );

            when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
            when(userMapper.toDto(mockUser)).thenReturn(expectedDto);

            UserDTO result = userService.findById(userId);

            assertNotNull(result, "Result should not be null.");
            assertEquals(expectedDto, result, "The returned DTO does not match the expected DTO.");

            verify(userRepository, times(1)).findById(userId);
            verify(userMapper, times(1)).toDto(mockUser);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when user does not exist")
        void findById_WhenUserDoesNotExist_ShouldThrowResourceNotFoundException() {
            UUID userId = UUID.randomUUID();
            when(userRepository.findById(userId)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> {
                userService.findById(userId);
            });

            verify(userRepository, times(1)).findById(userId);
            verify(userMapper, never()).toDto(any(User.class));
        }
    }

    @Nested
    @DisplayName("Tests for the method: findAll()")
    class FindAllUserTests {
        @Test
        @DisplayName("Should return a page of UserDTOs when users are found")
        void findAll_shouldReturnUserDtoPage_whenUsersExist() {
            String searchTerm = "test";
            Pageable pageable = PageRequest.of(0, 10);

            User user = new User();
            List<User> userList = Collections.singletonList(user);
            Page<User> userPage = new PageImpl<>(userList, pageable, 1);

            when(userRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(userPage);

            Page<UserDTO> result = userService.findAll(searchTerm, pageable);

            assertNotNull(result);
            assertEquals(1, result.getTotalElements(), "The total number of elements should be 1.");
            verify(userMapper, times(1)).toDto(user);
            verify(userRepository, times(1)).findAll(any(Specification.class), eq(pageable));
        }

        @Test
        @DisplayName("Should return an empty page when no users match the criteria")
        void findAll_shouldReturnEmptyPage_whenNoUsersMatch() {
            String searchTerm = "nonexistent";
            Pageable pageable = PageRequest.of(0, 10);

            Page<User> emptyPage = Page.empty(pageable);

            when(userRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(emptyPage);

            Page<UserDTO> result = userService.findAll(searchTerm, pageable);

            assertNotNull(result);
            assertTrue(result.isEmpty(), "The returned page should be empty.");

            verify(userRepository, times(1)).findAll(any(Specification.class), eq(pageable));
            verify(userMapper, never()).toDto(any(User.class));
        }
    }

    @Nested
    @DisplayName("Tests for the method: delete()")
    class DeleteUserTests {
        @Test
        @DisplayName("Should call deleteById when user exists")
        void delete_shouldSucceed_whenUserExists() {
            UUID userId = UUID.randomUUID();
            when(userRepository.existsById(userId)).thenReturn(true);
            doNothing().when(userRepository).deleteById(userId);

            assertDoesNotThrow(() -> userService.delete(userId));

            verify(userRepository, times(1)).existsById(userId);
            verify(userRepository, times(1)).deleteById(userId);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when user does not exist")
        void delete_shouldThrowResourceNotFoundException_whenUserDoesNotExist() {
            UUID userId = UUID.randomUUID();
            when(userRepository.existsById(userId)).thenReturn(false);

            assertThrows(ResourceNotFoundException.class, () -> userService.delete(userId));
            verify(userRepository, times(1)).existsById(userId);
            verify(userRepository, never()).deleteById(any(UUID.class));
        }
    }
}