package com.aerosense.application;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.aerosense.persistence.ObjectEntity;
import com.aerosense.persistence.ObjectRepository;

@Service
public class CommandActionExecutor {

    private static final String SENSOR_TYPE = "sensor";
    private static final String REGULATOR_TYPE = "regulator";
    private static final Pattern SEAT_ID_PATTERN = Pattern.compile("(\\d+)([A-Za-z]+)");

    private final ObjectRepository objectRepository;
    private String springApplicationName;

    public CommandActionExecutor(ObjectRepository objectRepository) {
        this.objectRepository = objectRepository;
    }

    @Value("${spring.application.name:aerosense}")
    public void setSpringApplicationName(String springApplicationName) {
        this.springApplicationName = springApplicationName;
    }

    public void execute(String command, ObjectBoundary targetObject, Map<String, Object> commandAttributes) {
        Map<String, Object> attributes = commandAttributes == null ? Map.of() : commandAttributes;

        switch (command) {
        case "RestartDevice":
            restartDevice(requireTarget(targetObject));
            break;
        case "ActivateRegulator":
            setRegulatorStatus(requireTarget(targetObject), "active");
            break;
        case "DeactivateRegulator":
            setRegulatorStatus(requireTarget(targetObject), "inactive");
            break;
        case "TriggerSeatTracker":
            updateSeatTracker();
            break;
        case "TriggerAmbientMeasurements":
            updateAmbientMeasurements();
            break;
        case "UpdateRegulator":
            updateRegulator(requireTarget(targetObject), requiredNumber(attributes, "range"), requiredString(attributes, "seat"));
            break;
        case "CallFlightAttendant":
            callFlightAttendant(requireTarget(targetObject));
            break;
        case "UpdateDesiredTemperature":
            updateDesiredTemperature(
                    requiredString(attributes, "seat"),
                    requiredNumber(attributes, "value", "range"),
                    optionalString(attributes, "name", "desired_Temperature"));
            break;
        default:
            throw new BadRequestException("Invalid command");
        }
    }

    private void callFlightAttendant(ObjectBoundary targetObject) {
        String seatId = targetObject.getObjectId().getId();
        Matcher matcher = SEAT_ID_PATTERN.matcher(seatId);
        if (!matcher.matches()) {
            throw new BadRequestException("Invalid seat ID");
        }

        ObjectEntity call = new ObjectEntity();
        call.setObjectID(seatId + "-call");
        call.setSystemID(this.springApplicationName);
        call.setType("CallFlightAttendant");
        call.setAlias("CallFlightAttendant-" + seatId);
        call.setStatus("active");
        call.setCreationTimestamp(new Date());
        call.setUserSystemID(this.springApplicationName);
        call.setEmail("operator@operator.operator");
        call.setActive(true);
        call.setObjectDetails(Map.of(
                "seat", Map.of(
                        "row", Integer.parseInt(matcher.group(1)),
                        "col", matcher.group(2))));

        this.objectRepository.save(call);
    }

    private void restartDevice(ObjectBoundary targetObject) {
        if (!SENSOR_TYPE.equals(targetObject.getType()) && !REGULATOR_TYPE.equals(targetObject.getType())) {
            throw new BadRequestException("Invalid target object");
        }

        ObjectEntity device = findObject(targetObject.getObjectId().getId(), "Device not found");
        device.setActive(true);
        objectRepository.save(device);
    }

    private void setRegulatorStatus(ObjectBoundary targetObject, String status) {
        ObjectEntity device = findObject(targetObject.getObjectId().getId(), "Regulator not found");
        device.setStatus(status);
        objectRepository.save(device);
    }

    private void updateDesiredTemperature(String seat, double value, String name) {
        ObjectEntity device = findObject(seat, "Seat not found");
        Map<String, Object> details = new HashMap<>(device.getObjectDetails());
        details.put(name, value);
        device.setObjectDetails(details);
        this.objectRepository.save(device);
    }

    private void updateSeatTracker() {
        ObjectEntity seatTracker = findObject("ST", "Seat tracker not found");
        List<Map<String, Object>> seats = new ArrayList<>();

        objectRepository.findAll().stream()
                .filter(obj -> "seat".equals(obj.getType()) && !obj.getActive())
                .forEach(seat -> {
                    Matcher matcher = SEAT_ID_PATTERN.matcher(seat.getObjectID());
                    if (matcher.matches()) {
                        seats.add(Map.of(
                                "row", Integer.parseInt(matcher.group(1)),
                                "col", matcher.group(2)));
                    }
                });

        seatTracker.setObjectDetails(Map.of("badSeats", seats));
        objectRepository.save(seatTracker);
    }

    private void updateAmbientMeasurements() {
        Map<String, List<ObjectEntity>> sensorsByType = objectRepository.findAll().stream()
                .filter(obj -> SENSOR_TYPE.equals(obj.getType()) && obj.getObjectID().matches("S-\\w+-\\w+"))
                .collect(Collectors.groupingBy(sensor -> sensor.getObjectID().split("-")[2]));

        sensorsByType.forEach((sensorType, sensors) -> {
            double meanMeasurement = sensors.stream()
                    .mapToDouble(this::currentMeasurement)
                    .average()
                    .orElse(0.0);

            ObjectEntity ambientMeasurement = new ObjectEntity();
            ambientMeasurement.setObjectID(UUID.randomUUID().toString());
            ambientMeasurement.setSystemID(this.springApplicationName);
            ambientMeasurement.setType("AmbientMeasurement");
            ambientMeasurement.setAlias("AmbientMeasurement-" + sensorType);
            ambientMeasurement.setStatus("active");
            ambientMeasurement.setCreationTimestamp(new Date());
            ambientMeasurement.setUserSystemID(this.springApplicationName);
            ambientMeasurement.setEmail("operator@operator.operator");
            ambientMeasurement.setActive(true);
            ambientMeasurement.setObjectDetails(Map.of(
                    "measurement", meanMeasurement,
                    "time", Instant.now().toEpochMilli()));

            objectRepository.save(ambientMeasurement);
        });
    }

    private void updateRegulator(ObjectBoundary targetObject, double range, String seat) {
        if (range == 0) {
            throw new BadRequestException("Range must not be zero");
        }

        String regulatorType = optionalString(targetObject.getObjectDetails(), "regulator_type", null);
        if (regulatorType == null) {
            throw new BadRequestException("Missing regulator type");
        }

        ObjectEntity sensor = findObject("S-" + seat + "-" + regulatorType, "Sensor not found");
        ObjectEntity currentSeat = findObject(seat, "Seat not found");
        ObjectEntity regulator = findObject("R-" + seat + "-" + regulatorType, "Regulator not found");

        double currentValue = currentMeasurement(sensor);
        double desiredValue = requiredNumber(currentSeat.getObjectDetails(), "desired_" + regulatorType);
        double power = Math.max(-100, Math.min(100, (desiredValue - currentValue) / range * 100));

        Map<String, Object> details = new HashMap<>(regulator.getObjectDetails());
        details.put("power_value", power);
        details.put("regulator_type", regulator.getObjectDetails().get("regulator_type"));
        regulator.setObjectDetails(details);
        this.objectRepository.save(regulator);
    }

    private ObjectBoundary requireTarget(ObjectBoundary targetObject) {
        if (targetObject == null || targetObject.getObjectId() == null || targetObject.getObjectId().getId() == null) {
            throw new BadRequestException("Missing target object");
        }
        return targetObject;
    }

    private ObjectEntity findObject(String id, String message) {
        return objectRepository.findById(id).orElseThrow(() -> new NotFoundException(message));
    }

    private double currentMeasurement(ObjectEntity sensor) {
        Object measure = sensor.getObjectDetails().getOrDefault("current_measure", 0);
        return measure instanceof Number number ? number.doubleValue() : 0.0;
    }

    private String optionalString(Map<String, Object> attributes, String key, String defaultValue) {
        Object value = attributes == null ? null : attributes.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof String stringValue && !stringValue.isBlank()) {
            return stringValue;
        }
        throw new BadRequestException("Invalid " + key);
    }

    private String requiredString(Map<String, Object> attributes, String key) {
        String value = optionalString(attributes, key, null);
        if (value == null) {
            throw new BadRequestException("Missing " + key);
        }
        return value;
    }

    private double requiredNumber(Map<String, Object> attributes, String... keys) {
        for (String key : keys) {
            Object value = attributes == null ? null : attributes.get(key);
            if (value instanceof Number number) {
                return number.doubleValue();
            }
        }
        throw new BadRequestException("Missing " + keys[0]);
    }
}
