package com.aerosense.persistence;

import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "commands")
public class CommandEntity {

    @Id
    private String commandID;
    private String systemID;
    private String command;
    private String objectID;
    private String objectSystemID;
    private String invocationTimestamp;
    private String userSystemID;
    private String email;
    private Map<String, Object> commandAttributes;

    public CommandEntity() { }

    public CommandEntity(String commandID, String systemID, String command, String objectID, String objectSystemID,
            String invocationTimestamp, String userSystemID, String email, Map<String, Object> commandAttributes) {
        this.commandID = commandID;
        this.systemID = systemID;
        this.command = command;
        this.objectID = objectID;
        this.objectSystemID = objectSystemID;
        this.invocationTimestamp = invocationTimestamp;
        this.userSystemID = userSystemID;
        this.email = email;
        this.commandAttributes = commandAttributes;
    }

    public String getCommandID() {
        return commandID;
    }

    public void setCommandID(String commandID) {
        this.commandID = commandID;
    }

    public String getSystemID() {
        return systemID;
    }

    public void setSystemID(String systemID) {
        this.systemID = systemID;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getObjectID() {
        return objectID;
    }

    public void setObjectID(String objectID) {
        this.objectID = objectID;
    }

    public String getObjectSystemID() {
        return objectSystemID;
    }

    public void setObjectSystemID(String objectSystemID) {
        this.objectSystemID = objectSystemID;
    }

    public String getInvocationTimestamp() {
        return invocationTimestamp;
    }

    public void setInvocationTimestamp(String invocationTimestamp) {
        this.invocationTimestamp = invocationTimestamp;
    }

    public String getUserSystemID() {
        return userSystemID;
    }

    public void setUserSystemID(String userSystemID) {
        this.userSystemID = userSystemID;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Map<String, Object> getCommandAttributes() {
        return commandAttributes;
    }

    public void setCommandAttributes(Map<String, Object> commandAttributes) {
        this.commandAttributes = commandAttributes;
    }

    @Override
    public String toString() {
        return "CommandEntity [commandID=" + commandID + ", systemID=" + systemID + ", command=" + command
                + ", objectID=" + objectID + ", objectSystemID=" + objectSystemID + ", invocationTimestamp="
                + invocationTimestamp + ", userSystemID=" + userSystemID + ", email=" + email + ", commandAttributes="
                + commandAttributes + "]";
    }
}
