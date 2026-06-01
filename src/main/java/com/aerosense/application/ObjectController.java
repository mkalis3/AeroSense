package com.aerosense.application;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "${aerosense.cors.allowed-origins:http://localhost:3000}")
@RestController
@RequestMapping(path = { "/objects" })
public class ObjectController {

    private final ObjectMessageService objectService;
    private final UserService userService;

    public ObjectController(ObjectMessageService objectService, UserService userService) {
        this.objectService = objectService;
        this.userService = userService;
    }

    @PostMapping(
            path = "/sendMessage",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ObjectBoundary sendMessage(@RequestBody ObjectBoundary object) {
        return objectService.sendMessage(object);
    }

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ObjectBoundary createObject(@RequestBody ObjectBoundary object) {
        return objectService.create(object, userService.getRole(object.getCreatedBy().getSystemID(), object.getCreatedBy().getEmail()));
    }

    @PutMapping(
        path = "/{systemID}/{objectId}",
        consumes = MediaType.APPLICATION_JSON_VALUE)
    public void updateObject(@PathVariable("systemID") String systemId,
                             @PathVariable("objectId") String objectId,
                             @RequestParam(name = "userSystemID", required = false) String userSystemID,
                             @RequestParam(name = "userEmail", required = false) String userEmail,
                             @RequestBody ObjectBoundary object) {
        objectService.update(objectId, object, userService.getRole(userSystemID, userEmail));
    }

    @GetMapping(
        path = "/{systemID}/{objectId}",
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ObjectBoundary getObject(@PathVariable("systemID") String systemId,
                                    @PathVariable("objectId") String objectId,
                                    @RequestParam(name = "userSystemID", required = false) String userSystemID,
                                    @RequestParam(name = "userEmail", required = false) String userEmail) {
        return objectService.getById(objectId, userService.getRole(userSystemID, userEmail));
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ObjectBoundary> getAllObjects(
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
        return objectService.getAll(userService.getRole(userSystemID, userEmail), size, page);
    }

    @PutMapping(
        path = "/{parentSystemID}/{parentObjectId}/children",
        consumes = MediaType.APPLICATION_JSON_VALUE)
    public void bindChildToParent(@PathVariable("parentSystemID") String parentSystemId,
                                  @PathVariable("parentObjectId") String parentObjectId,
                                  @RequestParam(name = "userSystemID", required = false) String userSystemID,
                                  @RequestParam(name = "userEmail", required = false) String userEmail,
                                  @RequestBody ObjectChildIdBoundary child) {
        objectService.bindObjects(parentSystemId, parentObjectId, child.getSystemID(), child.getObjectID(), userService.getRole(userSystemID, userEmail));
    }

    @GetMapping(
        path = "/{parentSystemID}/{parentObjectId}/children",
        produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ObjectBoundary> getChildrenOfObject(
            @PathVariable("parentSystemID") String parentSystemId,
            @PathVariable("parentObjectId") String parentObjectId,
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
        return objectService.getChildren(parentSystemId, parentObjectId, userService.getRole(userSystemID, userEmail), size, page);
    }

    @GetMapping(
        path = "/{childSystemID}/{childObjectId}/parents",
        produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ObjectBoundary> getParentsOfObject(
            @PathVariable("childSystemID") String childSystemId,
            @PathVariable("childObjectId") String childObjectId,
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
        return objectService.getParents(childSystemId, childObjectId, userService.getRole(userSystemID, userEmail), size, page);
    }

    @GetMapping(
        path = "search/byAliasPattern/{pattern}",
        produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ObjectBoundary> getObjectsByAliasPattern(
            @PathVariable("pattern") String aliasPattern,
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
        return objectService.searchByAliasPattern(userService.getRole(userSystemID, userEmail), aliasPattern, size, page);
    }

    @GetMapping(
        path = "search/byAlias/{alias}",
        produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ObjectBoundary> getObjectsByAlias(
            @PathVariable("alias") String alias,
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
        return objectService.searchByAlias(userService.getRole(userSystemID, userEmail), alias, size, page);
    }

    @GetMapping(path = "/search/byType/{type}", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ObjectBoundary> searchByType(
            @PathVariable("type") String type,
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
        return objectService.searchByType(type, userService.getRole(userSystemID, userEmail), size, page);
    }

    @GetMapping(path = "/search/byStatus/{status}", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ObjectBoundary> searchByStatus(
            @PathVariable("status") String status,
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
        return objectService.searchByStatus(status, userService.getRole(userSystemID, userEmail), size, page);
    }

    @GetMapping(path = "/search/byTypeAndStatus/{type}/{status}", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ObjectBoundary> searchByTypeAndStatus(
            @PathVariable("type") String type,
            @PathVariable("status") String status,
            @RequestParam(name = "userSystemID", required = false) String userSystemID,
            @RequestParam(name = "userEmail", required = false) String userEmail,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
        return objectService.searchByTypeAndStatus(type, status, userService.getRole(userSystemID, userEmail), size, page);
    }
}
