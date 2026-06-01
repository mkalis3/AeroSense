package com.aerosense.application;

import org.springframework.stereotype.Component;

import com.aerosense.persistence.CommandEntity;

@Component
public class CommandConverter {

    public CommandBoundary toBoundary(CommandEntity entity) {
        if (entity == null) {
            return null;
        }

        CommandBoundary boundary = new CommandBoundary();
        boundary.setCommandId(new CommandID(entity.getCommandID(), entity.getSystemID()));
        boundary.setCommand(entity.getCommand());
        boundary.setInvocationTimestamp(entity.getInvocationTimestamp());
        boundary.setInvokedBy(new UserID(entity.getEmail(), entity.getUserSystemID()));
        boundary.setTargetObject(new ObjectID(entity.getObjectID(), entity.getObjectSystemID()));
        boundary.setCommandAttributes(entity.getCommandAttributes());

        return boundary;
    }

    public CommandEntity toEntity(CommandBoundary boundary) {
        if (boundary == null) {
            return null;
        }

        CommandEntity entity = new CommandEntity();
        entity.setCommandID(boundary.getCommandId().getCommandId());
        entity.setSystemID(boundary.getCommandId().getSystemID());
        entity.setCommand(boundary.getCommand());
        entity.setInvocationTimestamp(boundary.getInvocationTimestamp());
        entity.setEmail(boundary.getInvokedBy().getEmail());
        entity.setUserSystemID(boundary.getInvokedBy().getSystemID());
        entity.setObjectID(boundary.getTargetObject().getId());
        entity.setObjectSystemID(boundary.getTargetObject().getSystemID());
        entity.setCommandAttributes(boundary.getCommandAttributes());

        return entity;
    }
}
