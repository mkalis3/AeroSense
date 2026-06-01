package com.aerosense.application;

import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.aerosense.persistence.ObjectEntity;
import com.aerosense.persistence.ObjectRepository;

@Component
public class JmsMessagingListener {

    private final ObjectMapper jackson;
    private final ObjectRepository objectRepository;

    public JmsMessagingListener(ObjectRepository objectRepository) {
        this.jackson = new ObjectMapper();
        this.objectRepository = objectRepository;
    }

    @JmsListener(destination = "${aerosense.messaging.target-name}", containerFactory = "aerosenseJmsFactory")
    public void receiveAsyncMessage (String json) {
        try {
            ObjectBoundary boundary = this.jackson
                    .readValue(json, ObjectBoundary.class);

            ObjectEntity entity = this.objectRepository.findById(boundary.getObjectId().getId()).orElseThrow(
                    () -> new NotFoundException("Could not find object with ID: " + boundary.getObjectId().getId()));

            if (boundary.getObjectDetails() != null)
                entity.setObjectDetails(boundary.getObjectDetails());
            if (boundary.getType() != null)
                entity.setType(boundary.getType());
            if (boundary.getActive() != null)
                entity.setActive(boundary.getActive());
            if (boundary.getAlias() != null)
                entity.setAlias(boundary.getAlias());
            if (boundary.getStatus() != null)
                entity.setStatus(boundary.getStatus());

            this.objectRepository.save(entity);

        }catch (Exception e) {
            throw new BadRequestException("Invalid asynchronous object update: " + e.getMessage());
        }
    }


}
