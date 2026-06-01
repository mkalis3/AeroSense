
package com.aerosense.application;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminController.class)
@Import(GlobalExceptionHandler.class)
@ContextConfiguration(classes = AdminController.class)
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private ObjectService objectService;

    @MockitoBean
    private CommandService commandService;

    @Nested
    @DisplayName("User")
    class User {

        @Test
        void deleteAllUsers_shouldCallUserService() throws Exception {
            mockMvc.perform(delete("/admin/users")).andExpect(status().isOk());
            verify(userService).cleanUp(null, null);
        }

        @Test
        void getAllUsers_shouldCallUserService() throws Exception {
            mockMvc.perform(get("/admin/users")).andExpect(status().isOk());
            verify(userService).getAll(null, null, 10, 0);
        }
    }

    @Nested
    @DisplayName("Object")
    class Object {

        @Test
        void deleteAllObjects_shouldCallObjectService() throws Exception {
            mockMvc.perform(delete("/admin/objects")).andExpect(status().isOk());
            verify(objectService).cleanUp(null);
        }
    }

    @Nested
    @DisplayName("Command")
    class Command {

        @Test
        void deleteAllCommands_shouldCallCommandService() throws Exception {
            mockMvc.perform(delete("/admin/commands")).andExpect(status().isOk());
            verify(commandService).cleanUp(null);
        }

        @Test
        void getAllCommands_shouldCallCommandService() throws Exception {
            mockMvc.perform(get("/admin/commands")).andExpect(status().isOk());
            verify(commandService).getAll(null, 10, 0);
        }
    }
}
