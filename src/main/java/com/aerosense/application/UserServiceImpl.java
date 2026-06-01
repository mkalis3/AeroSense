package com.aerosense.application;

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aerosense.persistence.UserEntity;
import com.aerosense.persistence.UserRepository;
import com.aerosense.persistence.UserRole;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserConverter userConverter;
    private String springApplicationName;

    private static final String EMAIL_REGEX = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public UserServiceImpl(UserRepository userRepository, UserConverter userConverter) {
        this.userRepository = userRepository;
        this.userConverter = userConverter;
    }

    @Value("${spring.application.name:aerosense}")
    public void setSpringApplicationName(String springApplicationName) {
        this.springApplicationName = springApplicationName;
    }

    @Override
    @Transactional(readOnly = false)
    public UserBoundary create(NewUserBoundary user) {
        if (!isValidEmail(user.getEmail())) {
            throw new BadRequestException("Invalid email");
        }

        if (user.getRole() != UserRole.ADMIN && user.getRole() != UserRole.END_USER && user.getRole() != UserRole.OPERATOR) {
            throw new BadRequestException("Invalid role");
        }

        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new BadRequestException("Missing username");
        }
        if (user.getAvatar() == null || user.getAvatar().isBlank()) {
            throw new BadRequestException("Missing Avatar");
        }

        UserEntity entity = this.userConverter.toEntity(user, springApplicationName);
        return this.userConverter.toBoundary(this.userRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserBoundary> getAll(String userSystemID, String userEmail, int size, int page) {
        if (this.getRole(userSystemID, userEmail) != UserRole.ADMIN) {
            throw new UnauthorizedException("You are not authorized to perform this action");
        }

        return StreamSupport.stream(this.userRepository.findAll(PageRequest.of(page, size)).spliterator(), false)
                .map(this.userConverter::toBoundary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserBoundary getById(String email, String systemID) {
        UserEntity entity = this.userRepository.findByEmailAndSystemID(email, systemID);
        if (entity == null) {
            throw new NotFoundException("User email not found");
        }
        return this.userConverter.toBoundary(entity);
    }

    @Override
    @Transactional(readOnly = false)
    public void update(String userEmail, String systemID, UserBoundary update) {
        UserEntity entity = this.userRepository.findByEmailAndSystemID(userEmail, systemID);
        if (entity == null) {
            throw new NotFoundException("User email not found");
        }

        if (update.getUserID() != null
                && update.getUserID().getSystemID() != null
                && !Objects.equals(update.getUserID().getSystemID(), entity.getUserSystemID())) {
            throw new BadRequestException("SystemID cannot be updated");
        }

        if (update.getUserID() != null
                && update.getUserID().getEmail() != null
                && !Objects.equals(update.getUserID().getEmail(), entity.getUserID())) {
            throw new BadRequestException("Email cannot be updated");
        }

        if (update.getUsername() != null && !update.getUsername().isBlank()) {
            entity.setUsername(update.getUsername());
        }
        if (update.getAvatar() != null && !update.getAvatar().isBlank()) {
            entity.setAvatar(update.getAvatar());
        }
        if (update.getRole() != null) {
            entity.setRole(update.getRole());
        }

        this.userRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = false)
    public void deleteById(String id) {
        this.userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = false)
    public void cleanUp(String userSystemID, String userEmail) {
        if (this.getRole(userSystemID, userEmail) != UserRole.ADMIN) {
            throw new UnauthorizedException("You are not authorized to perform this action");
        }
        this.userRepository.deleteAll();
    }

    @Override
    public UserRole getRole(String userSystemID, String email) {
        return this.getById(email, userSystemID).getRole();
    }
}
