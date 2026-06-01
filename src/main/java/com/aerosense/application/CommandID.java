package com.aerosense.application;

import java.util.Objects;

public class CommandID {

    private String commandId;
    private String systemID;

    public CommandID() { }

    public CommandID(String commandId) {
        this.commandId = commandId;
    }

    public CommandID(String commandId, String systemID) {
        setSystemID(systemID);
        setCommandId(commandId);
    }

    public String getCommandId() {
        return commandId;
    }

    public void setCommandId(String commandId) {
        this.commandId = commandId;
    }

    public String getSystemID() {
        return systemID;
    }

    public void setSystemID(String systemID) {
        this.systemID = systemID;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof CommandID other)) {
            return false;
        }
        return Objects.equals(commandId, other.commandId)
                && Objects.equals(systemID, other.systemID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(commandId, systemID);
    }

    @Override
    public String toString() {
        return "CommandID [commandId=" + commandId + ", systemID=" + getSystemID() + "]";
    }
}
