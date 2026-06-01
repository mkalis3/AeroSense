package com.aerosense.application;

import java.util.HashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ObjectMessagePublisher {

    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;
    private String jmsTarget;

    public ObjectMessagePublisher(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = new ObjectMapper();
        this.jmsTemplate.setDeliveryDelay(3000);
    }

    @Value("${aerosense.messaging.target-name:aerosense.object-updates}")
    public void setJmsTarget(String jmsTarget) {
        this.jmsTarget = jmsTarget;
    }

    public void publishUpdate(ObjectBoundary update) {
        try {
            String messageJson = this.objectMapper.writeValueAsString(update);
            this.jmsTemplate.convertAndSend(this.jmsTarget, messageJson);
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Invalid object format: " + e.getMessage());
        }
    }

    public ObjectBoundary sendMessage(ObjectBoundary message) {
        if (message.getObjectDetails() == null) {
            message.setObjectDetails(new HashMap<>());
        }
        message.getObjectDetails().put("messageStatus", "sending...");
        publishUpdate(message);
        return message;
    }
}
