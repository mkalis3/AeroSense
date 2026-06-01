package com.aerosense.application;

import com.aerosense.persistence.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.MockitoAnnotations.openMocks;

public class CommandServiceImplTest {

    @Mock
    private CommandRepository commandRepository;
    @Mock
    private CommandConverter commandConverter;
    @Mock
    private CommandActionExecutor commandActionExecutor;

    @InjectMocks
    private CommandServiceImpl commandService;

    @BeforeEach
    void setUp() {
        openMocks(this);
        commandService.setSpringApplicationName("testApp");
    }

    @Nested
    @DisplayName("Create Command")
    class CreateCommand {

        @Test
        void create_shouldThrow_whenUserIsNotEndUser() {
            CommandBoundary cmd = new CommandBoundary();
            cmd.setInvokedBy(new UserID("testApp", "notUser@example.com"));
            cmd.setCommand("Command");

            UnauthorizedException ex = assertThrows(UnauthorizedException.class, () -> commandService.create(cmd, UserRole.ADMIN, null));
            assertEquals("Only users can invoke commands", ex.getMessage());
        }

        @Test
        void create_shouldThrow_whenCommandIsMissing() {
            CommandBoundary cmd = new CommandBoundary();
            cmd.setInvokedBy(new UserID("testApp", "user@example.com"));

            BadRequestException ex = assertThrows(BadRequestException.class, () -> commandService.create(cmd, UserRole.END_USER, null));
            assertEquals("Missing command", ex.getMessage());
        }

        @Test
        void create_shouldPersistCommand_whenRequestIsValid() {
            CommandBoundary command = new CommandBoundary();
            command.setCommand("RestartDevice");
            command.setCommandAttributes(new HashMap<>());
            ObjectBoundary targetObject = new ObjectBoundary();
            CommandEntity entity = new CommandEntity();
            CommandBoundary saved = new CommandBoundary();

            when(commandConverter.toEntity(command)).thenReturn(entity);
            when(commandRepository.save(entity)).thenReturn(entity);
            when(commandConverter.toBoundary(entity)).thenReturn(saved);

            CommandBoundary result = commandService.create(command, UserRole.END_USER, targetObject);

            assertSame(saved, result);
            assertNotNull(command.getCommandId());
            verify(commandActionExecutor).execute(eq("RestartDevice"), eq(targetObject), eq(command.getCommandAttributes()));
            verify(commandRepository).save(entity);
        }

    }

    @Nested
    @DisplayName("Get Command")
    class GetCommand {

        @Test
        void getById_shouldReturnCommand() {
            CommandEntity entity = new CommandEntity();
            CommandBoundary boundary = new CommandBoundary();

            when(commandRepository.findById("123")).thenReturn(Optional.of(entity));
            when(commandConverter.toBoundary(entity)).thenReturn(boundary);

            Optional<CommandBoundary> result = commandService.getById("123");

            assertTrue(result.isPresent());
            assertEquals(boundary, result.get());
        }

        @Test
        void getById_shouldReturnEmpty_whenNotFound() {
            when(commandRepository.findById("missing")).thenReturn(Optional.empty());

            Optional<CommandBoundary> result = commandService.getById("missing");

            assertTrue(result.isEmpty());
        }

        @Test
        void getAll_shouldThrow_whenUserIsNotAdmin() {

            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> commandService.getAll(UserRole.END_USER, 10, 0));

            assertEquals("Only admin can get all commands", ex.getMessage());
        }

        @Test
        void getAll_shouldReturnList_whenUserIsAdmin() {
            CommandEntity entity = new CommandEntity();
            CommandBoundary boundary = new CommandBoundary();

            when(commandRepository.findAll(any(PageRequest.class))).thenReturn(new PageImpl<>(List.of(entity)));
            when(commandConverter.toBoundary(entity)).thenReturn(boundary);

            List<CommandBoundary> result = commandService.getAll(UserRole.ADMIN, 10, 0);

            assertEquals(1, result.size());
            assertSame(boundary, result.get(0));
        }
    }

    @Nested
    @DisplayName("Update Command")
    class UpdateCommand {
        @Test
        void update_shouldThrowAlways() {
            MethodNotAllowedException ex = assertThrows(MethodNotAllowedException.class,
                    () -> commandService.update("1", new CommandBoundary()));

            assertEquals("Updating a command is not supported", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("Delete Command")
    class DeleteCommand {

        @Test
        void deleteById_shouldCallRepository() {
            commandService.deleteById("123");
            verify(commandRepository).deleteById("123");
        }

        @Test
        void cleanUp_shouldThrow_whenUserIsNotAdmin() {

            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> commandService.cleanUp(UserRole.END_USER));

            assertEquals("Only admin can clean up", ex.getMessage());
        }

        @Test
        void cleanUp_shouldDeleteAll_whenUserIsAdmin() {
            commandService.cleanUp(UserRole.ADMIN);

            verify(commandRepository).deleteAll();
        }
    }
}
