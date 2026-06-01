package com.aerosense.application;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.aerosense.persistence.CommandRepository;
import com.aerosense.persistence.ObjectEntity;
import com.aerosense.persistence.ObjectRepository;
import com.aerosense.persistence.UserEntity;
import com.aerosense.persistence.UserRepository;
import com.aerosense.persistence.UserRole;

@Component
@Profile("dev")
public class DataInitializer implements CommandLineRunner {

    private static final Log LOGGER = LogFactory.getLog(DataInitializer.class);
    private static final String[] SEAT_COLUMNS = {"A", "B", "C", "D", "E", "F"};
    private static final String[] SENSOR_TYPES = {"CO2", "Oxygen", "Altitude", "AirQuality", "AirPressure", "Humidity", "Temperature"};
    private static final int SEAT_ROWS = 12;

    private final UserRepository userRepository;
    private final ObjectRepository objectRepository;
    private final CommandRepository commandRepository;
    private String springApplicationName;

    public DataInitializer(UserRepository userRepository,
                           ObjectRepository objectRepository,
                           CommandRepository commandRepository) {
        this.userRepository = userRepository;
        this.objectRepository = objectRepository;
        this.commandRepository = commandRepository;
    }

    @Value("${spring.application.name:aerosense}")
    public void setSpringApplicationName(String springApplicationName) {
        this.springApplicationName = springApplicationName;
    }

    @Override
    public void run(String... args) {
        this.userRepository.deleteAll();
        this.objectRepository.deleteAll();
        this.commandRepository.deleteAll();

        createUser("enduser@enduser.enduser", UserRole.END_USER, "end user", "end-user-avatar");
        createUser("operator@operator.operator", UserRole.OPERATOR, "operator", "operator-avatar");
        createUser("admin@admin.admin", UserRole.ADMIN, "admin", "admin-avatar");

        initializeSeatDevices();
        initializeCabinMonitoringObjects();
        initializeSeatUsers();

        LOGGER.info("Loaded AeroSense development data");
    }

    private void bindObjects(String parentObjectId, String childObjectId) {
        ObjectEntity parent = this.objectRepository.findById(parentObjectId)
                .filter(p -> p.getSystemID().equals(this.springApplicationName))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parent not found"));

        ObjectEntity child = this.objectRepository.findById(childObjectId)
                .filter(c -> c.getSystemID().equals(this.springApplicationName))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Child not found"));

        parent.getChildrenIDs().add(child.getObjectID());
        child.getParentIDs().add(parent.getObjectID());

        this.objectRepository.save(parent);
        this.objectRepository.save(child);
    }

    private void initializeCabinMonitoringObjects() {
        ObjectEntity seatTrackerEntity = object("ST", "SeatTracker", "SeatTracker", "active", true, new HashMap<>());
        this.objectRepository.save(seatTrackerEntity);

        for (String type : SENSOR_TYPES) {
            ObjectEntity sensorEntity = object(
                    "Amb-" + type,
                    "AmbientSensor",
                    "AmbientSensor-" + type,
                    "active",
                    true,
                    Map.of("current_measure", 0.0, "sensor_type", type));
            this.objectRepository.save(sensorEntity);
        }
    }

    private void initializeSeatDevices() {
        for (String column : SEAT_COLUMNS) {
            for (int row = 1; row <= SEAT_ROWS; row++) {
                String seatId = row + column;

                ObjectEntity seatEntity = object(
                        seatId,
                        "seat",
                        "SEAT-" + seatId,
                        "active",
                        true,
                        Map.of(
                                "desired_Temperature", 22.0,
                                "desired_Humidity", 50.0,
                                "desired_CO2", 700.0,
                                "desired_Oxygen", 21.0,
                                "desired_AirQuality", 250.0));
                this.objectRepository.save(seatEntity);

                for (String type : SENSOR_TYPES) {
                    ObjectEntity sensorEntity = object(
                            "S-" + seatId + "-" + type,
                            "sensor",
                            type + " Sensor at seat " + seatId,
                            "active",
                            true,
                            Map.of("current_measure", 0.0, "sensor_type", type));
                    this.objectRepository.save(sensorEntity);

                    ObjectEntity regulatorEntity = object(
                            "R-" + seatId + "-" + type,
                            "regulator",
                            type + " Regulator at seat " + seatId,
                            "active",
                            true,
                            Map.of("power_value", 0.0, "regulator_type", type));
                    this.objectRepository.save(regulatorEntity);

                    bindObjects(seatId, "S-" + seatId + "-" + type);
                    bindObjects(seatId, "R-" + seatId + "-" + type);
                }
            }
        }

        LOGGER.info("Created 72 seats, 504 sensors, and 504 regulators");
    }

    private void initializeSeatUsers() {
        for (String column : SEAT_COLUMNS) {
            for (int row = 1; row <= SEAT_ROWS; row++) {
                String seatId = row + column;
                createUser(seatId + "@" + seatId + ".eu", UserRole.END_USER, seatId, "seat-avatar");
            }
        }
        LOGGER.info("Created 72 seat users");
    }

    private void createUser(String email, UserRole role, String username, String avatar) {
        UserEntity user = new UserEntity();
        user.setUserID(email);
        user.setUserSystemID(this.springApplicationName);
        user.setRole(role);
        user.setUsername(username);
        user.setAvatar(avatar);
        this.userRepository.save(user);
    }

    private ObjectEntity object(String id,
                                String type,
                                String alias,
                                String status,
                                boolean active,
                                Map<String, Object> details) {
        ObjectEntity entity = new ObjectEntity();
        entity.setObjectID(id);
        entity.setSystemID(this.springApplicationName);
        entity.setType(type);
        entity.setAlias(alias);
        entity.setStatus(status);
        entity.setCreationTimestamp(new Date());
        entity.setUserSystemID(this.springApplicationName);
        entity.setEmail("operator@operator.operator");
        entity.setActive(active);
        entity.setObjectDetails(details);
        return entity;
    }
}
