package com.aerosense.application;

import com.aerosense.persistence.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.MockitoAnnotations.openMocks;

import java.util.List;

public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserConverter userConverter;

    @InjectMocks
    private UserServiceImpl userService;
    private String springApplicationName;

    @BeforeEach
    void setUp() {
        openMocks(this);
        userService.setSpringApplicationName("testApp");
    }

    @Nested
    @DisplayName("Create User")
    class CreateUser {

        @Test
        void createUser_shouldThrow_whenEmailInvalid() {
            NewUserBoundary newUser = new NewUserBoundary("invalid-email", UserRole.END_USER, "User", "Avatar");
            BadRequestException ex = assertThrows(BadRequestException.class, () -> userService.create(newUser));
            assertEquals("Invalid email", ex.getMessage());
        }

        @Test
        void createUser_shouldThrow_whenRoleInvalid() {
            NewUserBoundary newUser = new NewUserBoundary("user@example.com", null, "User", "Avatar");
            BadRequestException ex = assertThrows(BadRequestException.class, () -> userService.create(newUser));
            assertEquals("Invalid role", ex.getMessage());
        }

        @Test
        void createUser_shouldThrow_whenUsernameMissing() {
            NewUserBoundary newUser = new NewUserBoundary("user@example.com", UserRole.END_USER, "", "avatar");
            BadRequestException ex = assertThrows(BadRequestException.class, () -> userService.create(newUser));
            assertEquals("Missing username", ex.getMessage());
        }

        @Test
        void createUser_shouldThrow_whenAvatarMissing() {
            NewUserBoundary newUser = new NewUserBoundary("user@example.com", UserRole.END_USER, "User", "");
            BadRequestException ex = assertThrows(BadRequestException.class, () -> userService.create(newUser));
            assertEquals("Missing Avatar", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("Get All")
    class GetAll {

        @Test
        void getAll_shouldReturnList_whenUserIsAdmin() {
            String userEmail = "admin@example.com";
            String userSystemID = springApplicationName;

            UserBoundary adminUser = new UserBoundary();
            adminUser.setRole(UserRole.ADMIN);

            UserEntity mockEntity = new UserEntity();
            UserBoundary boundary = new UserBoundary();

            when(userRepository.findByEmailAndSystemID(userEmail, userSystemID)).thenReturn(new UserEntity());
            when(userConverter.toBoundary(any(UserEntity.class))).thenReturn(adminUser).thenReturn(boundary);
            when(userRepository.findAll(PageRequest.of(0, 10))).thenReturn(new PageImpl<>(List.of(mockEntity)));

            List<UserBoundary> result = userService.getAll(userSystemID, userEmail, 10, 0);

            assertEquals(1, result.size());
            assertSame(boundary, result.get(0));
        }

        @Test
        void getAll_shouldThrow_whenUserIsNotAdmin() {
            String userEmail = "user@example.com";
            String userSystemID = springApplicationName;

            UserBoundary nonAdminUser = new UserBoundary();
            nonAdminUser.setRole(UserRole.END_USER);

            when(userRepository.findByEmailAndSystemID(userEmail, userSystemID)).thenReturn(new UserEntity());
            when(userConverter.toBoundary(any())).thenReturn(nonAdminUser);

            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> userService.getAll(userSystemID, userEmail, 10, 0));

            assertEquals("You are not authorized to perform this action", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("Update User")
    class UpdateUser {
        @Test
        void update_shouldThrow_whenUserNotFound() {
            when(userRepository.findByEmailAndSystemID("user@example.com", springApplicationName)).thenReturn(null);

            UserBoundary update = new UserBoundary();
            update.setUserID(new UserID(springApplicationName, "user@example.com"));

            NotFoundException ex = assertThrows(NotFoundException.class,
                    () -> userService.update("user@example.com", springApplicationName, update));

            assertEquals("User email not found", ex.getMessage());
        }

        @Test
        void update_shouldThrow_whenSystemIDIsChanged() {
            UserEntity existing = new UserEntity("user@example.com", springApplicationName, UserRole.END_USER, "OldName", "OldAvatar");

            UserBoundary update = new UserBoundary("user@example.com", springApplicationName+"1", UserRole.OPERATOR, "NewName", "NewAvatar");

            when(userRepository.findByEmailAndSystemID("user@example.com", springApplicationName)).thenReturn(existing);

            BadRequestException ex = assertThrows(BadRequestException.class,
                    () -> userService.update("user@example.com", springApplicationName, update));

            assertEquals("SystemID cannot be updated", ex.getMessage());
        }

        @Test
        void update_shouldThrow_whenEmailIsChanged() {
            UserEntity existing = new UserEntity("user@example.com", springApplicationName, UserRole.END_USER, "OldName", "OldAvatar");

            UserBoundary update = new UserBoundary("update@example.com", springApplicationName, UserRole.OPERATOR, "NewName", "NewAvatar");

            when(userRepository.findByEmailAndSystemID("user@example.com", springApplicationName)).thenReturn(existing);

            BadRequestException ex = assertThrows(BadRequestException.class,
                    () -> userService.update("user@example.com", springApplicationName, update));

            assertEquals("Email cannot be updated", ex.getMessage());
        }

        @Test
        void update_shouldSucceed_whenDataIsValid() {
            UserEntity existing = new UserEntity("user@example.com", springApplicationName, UserRole.END_USER, "OldName", "OldAvatar");

            UserBoundary update = new UserBoundary("user@example.com", springApplicationName, UserRole.OPERATOR, "NewName", "NewAvatar");

            when(userRepository.findByEmailAndSystemID("user@example.com", springApplicationName)).thenReturn(existing);

            userService.update("user@example.com", springApplicationName, update);

            assertEquals("NewName", existing.getUsername());
            assertEquals("NewAvatar", existing.getAvatar());
            assertEquals(UserRole.OPERATOR, existing.getRole());
            verify(userRepository).save(existing);
        }

    }

    @Nested
    @DisplayName("CleanUp")
    class CleanUp {
        @Test
        void cleanUp_shouldThrow_whenUserIsNotAdmin() {
            String userEmail = "user@example.com";
            String userSystemID = springApplicationName;

            UserBoundary nonAdmin = new UserBoundary();
            nonAdmin.setRole(UserRole.END_USER);

            when(userRepository.findByEmailAndSystemID(userEmail, userSystemID)).thenReturn(new UserEntity());
            when(userConverter.toBoundary(any())).thenReturn(nonAdmin);

            UnauthorizedException ex = assertThrows(UnauthorizedException.class, () ->
                    userService.cleanUp(userSystemID, userEmail));

            assertEquals("You are not authorized to perform this action", ex.getMessage());
        }

        @Test
        void cleanUp_shouldSucceed_whenUserIsAdmin() {
            String userEmail = "admin@example.com";
            String userSystemID = springApplicationName;

            UserBoundary admin = new UserBoundary();
            admin.setRole(UserRole.ADMIN);

            when(userRepository.findByEmailAndSystemID(userEmail, userSystemID)).thenReturn(new UserEntity());
            when(userConverter.toBoundary(any())).thenReturn(admin);

            userService.cleanUp(userSystemID, userEmail);

            verify(userRepository).deleteAll();
        }

    }
}
