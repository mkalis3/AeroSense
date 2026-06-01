package com.aerosense.application;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CommandController.class)
@Import(GlobalExceptionHandler.class)
@ContextConfiguration(classes = CommandController.class)
public class CommandControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CommandService commandService;

    @MockitoBean
    private ObjectService objectService;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void invokeCommand_shouldReturnCreatedCommand() throws Exception {
        CommandBoundary output = new CommandBoundary();
        when(commandService.create(any(), any(), any())).thenReturn(output);

        CommandBoundary boundary = new CommandBoundary();
        boundary.setCommand("RestartDevice");
        boundary.setInvokedBy(new UserID("email", "sys"));
        boundary.setTargetObject(new ObjectID("some-id", "some-system"));

        mockMvc.perform(post("/commands")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(boundary)))
                .andExpect(status().isOk());
    }
}
