package com.aerosense.application;

import java.util.Map;

import com.aerosense.persistence.CommandEntity;

public class CommandBoundary {
    private CommandID id;
    private String command;
    private ObjectID targetObject;
    private String invocationTimestamp;
    private UserID invokedBy;
    private Map<String, Object> commandAttributes;

    public CommandBoundary() {
    }


    public CommandID getCommandId() {
        return id;
    }

    public void setCommandId(CommandID commandId) {
        this.id = commandId;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public ObjectID getTargetObject() {
        return targetObject;
    }

    public void setTargetObject(ObjectID targetObject) {
        this.targetObject = targetObject;
    }

    public String getInvocationTimestamp() {
        return invocationTimestamp;
    }

    public void setInvocationTimestamp(String invocationTimestamp) {
        this.invocationTimestamp = invocationTimestamp;
    }

    public UserID getInvokedBy() {
        return invokedBy;
    }

    public void setInvokedBy(UserID invokedBy) {
        this.invokedBy = invokedBy;
    }

    public Map<String, Object> getCommandAttributes() {
        return commandAttributes;
    }

    public void setCommandAttributes(Map<String, Object> commandAttributes) {
        this.commandAttributes = commandAttributes;
    }

    @Override
    public String toString() {
        return "CommandBoundary [commandId=" + id + ", command=" + command + ", targetObject=" + targetObject
                + ", invocationTimestamp=" + invocationTimestamp + ", invokedBy=" + invokedBy + ", commandAttributes="
                + commandAttributes + "]";
    }

    public CommandEntity toEntity() {
        return new CommandEntity(
                this.getCommandId().getCommandId(),
                this.getCommandId().getSystemID(),
                this.getCommand(),
                this.getTargetObject().getId(),
                this.getTargetObject().getSystemID(),
                this.getInvocationTimestamp(),
                this.getInvokedBy().getSystemID(),
                this.getInvokedBy().getEmail(),
                this.getCommandAttributes()
        );
    }

}
