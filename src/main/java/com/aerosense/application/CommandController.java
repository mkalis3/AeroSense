package com.aerosense.application;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aerosense.persistence.UserRole;

@CrossOrigin(origins = "${aerosense.cors.allowed-origins:http://localhost:3000}")
@RestController
@RequestMapping(path = { "/commands" })
public class CommandController {

    private final CommandService commandService;
    private final UserService userService;
    private final ObjectService objectService;

    public CommandController(CommandService commandService, UserService userService, ObjectService objectService) {
        this.commandService = commandService;
        this.userService = userService;
        this.objectService = objectService;
    }

    @PostMapping(
        path = "",
        produces = MediaType.APPLICATION_JSON_VALUE,
        consumes = MediaType.APPLICATION_JSON_VALUE)
    public CommandBoundary invokeCommand(@RequestBody CommandBoundary command) {
        UserRole userRole = userService.getRole(command.getInvokedBy().getSystemID(), command.getInvokedBy().getEmail());
        return commandService.create(command, userRole, objectService.getById(command.getTargetObject().getId(), userRole));
    }
}
