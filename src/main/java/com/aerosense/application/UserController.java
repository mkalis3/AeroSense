package com.aerosense.application;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "${aerosense.cors.allowed-origins:http://localhost:3000}")
@RestController
@RequestMapping(path = "/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(
        path = "",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public UserBoundary createUser(@RequestBody NewUserBoundary newUser) {
        return userService.create(newUser);
    }

    @GetMapping(
        path = "/login/{systemID}/{userEmail}",
        produces = MediaType.APPLICATION_JSON_VALUE)
    public UserBoundary login(@PathVariable("systemID") String systemID,
                              @PathVariable("userEmail") String userEmail) {
        return userService.getById(userEmail, systemID);
    }

    @PutMapping(
        path = "/{systemID}/{userEmail}",
        consumes = MediaType.APPLICATION_JSON_VALUE)
    public void updateUser(@PathVariable("systemID") String systemID,
                           @PathVariable("userEmail") String userEmail,
                           @RequestBody UserBoundary newUser) {
        userService.update(userEmail, systemID, newUser);
    }

}
