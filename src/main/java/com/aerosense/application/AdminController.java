package com.aerosense.application;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@CrossOrigin(origins = "${aerosense.cors.allowed-origins:http://localhost:3000}")
@RestController
@RequestMapping(path = { "/admin" })
public class AdminController {
    private UserService userService;
    private ObjectService objectService;
    private CommandService commandService;

    public AdminController(ObjectService objectService, CommandService commandService, UserService userService) {
        this.objectService = objectService;
        this.commandService = commandService;
        this.userService = userService;
    }



    @DeleteMapping(path = "/users")
    public void deleteAllUsers(
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail) {
        this.userService.cleanUp(userSystemID, userEmail);
    }

    @DeleteMapping(path = "/objects")
    public void deleteAllObjects(
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail) {
        objectService.cleanUp(userService.getRole(userSystemID, userEmail));
    }

    @DeleteMapping(path = "/commands")
    public void deleteAllCommands(
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail) {
        this.commandService.cleanUp(userService.getRole(userSystemID, userEmail));

    }

    @GetMapping(path = "/users", produces = { MediaType.APPLICATION_JSON_VALUE })
    public List<UserBoundary> getAllUsers(
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
        return userService.getAll(userSystemID, userEmail, size, page);
    }

    @GetMapping(path = "/commands", produces = { MediaType.APPLICATION_JSON_VALUE })
    public List<CommandBoundary> getAllCommands(
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
        return commandService.getAll(userService.getRole(userSystemID, userEmail), size, page);
    }

}
