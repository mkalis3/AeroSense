package com.aerosense.application;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.aerosense.persistence.UserRole;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
@ContextConfiguration(classes = UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private NewUserBoundary validNewUser;
    private UserBoundary validEndUser;

    @BeforeEach
    void setup() {
        validNewUser = new NewUserBoundary("enduser@enduser.enduser", UserRole.END_USER, "EndUser", "avatar");
        validEndUser = new UserBoundary("enduser@enduser.enduser", "sysID", UserRole.END_USER, "EndUser", "avatar");
    }

    @Nested
    @DisplayName("Create User")
    class CreateUser {

        @Test
        void shouldCreateUserSuccessfully() throws Exception {
            when(userService.create(any(NewUserBoundary.class))).thenReturn(validEndUser);

            mockMvc.perform(post("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validNewUser)))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Login")
    class Login {

        @Test
        void shouldLoginSuccessfully() throws Exception {
            when(userService.getById("enduser@enduser.enduser", "sysID")).thenReturn(validEndUser);

            mockMvc.perform(get("/users/login/SystemA/user@example.com"))
                    .andExpect(status().isOk());
        }

        @Test
        void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
            when(userService.getById("nonexistent@example.com", "SystemA"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

            mockMvc.perform(get("/users/login/SystemA/nonexistent@example.com"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Update User")
    class UpdateUser {

        @Test
        void shouldUpdateSuccessfully() throws Exception {
            doNothing().when(userService).update(eq("enduser@enduser.enduser"), eq("sysID"), any(UserBoundary.class));

            mockMvc.perform(put("/users/SystemA/user@example.com")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validEndUser)))
                    .andExpect(status().isOk());
        }

        @Test
        void shouldReturnNotFoundForNonExistentUser() throws Exception {
            doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "User email not found"))
                .when(userService)
                .update(eq("nonexistent@example.com"), eq("SystemA"), any(UserBoundary.class));

            mockMvc.perform(put("/users/SystemA/nonexistent@example.com")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validEndUser)))
                    .andExpect(status().isNotFound());
        }
    }
}
