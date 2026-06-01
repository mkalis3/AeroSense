package com.aerosense.application;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aerosense.persistence.CommandEntity;
import com.aerosense.persistence.CommandRepository;
import com.aerosense.persistence.UserRole;

@Service
public class CommandServiceImpl implements CommandService {

    private final CommandRepository commandRepository;
    private final CommandConverter commandConverter;
    private final CommandActionExecutor commandActionExecutor;
    private String springApplicationName;

    public CommandServiceImpl(CommandRepository commandRepository,
                              CommandConverter commandConverter,
                              CommandActionExecutor commandActionExecutor) {
        this.commandRepository = commandRepository;
        this.commandConverter = commandConverter;
        this.commandActionExecutor = commandActionExecutor;
    }

    @Value("${spring.application.name:aerosense}")
    public void setSpringApplicationName(String springApplicationName) {
        this.springApplicationName = springApplicationName;
    }

    @Override
    @Transactional
    public CommandBoundary create(CommandBoundary command, UserRole userRole, ObjectBoundary targetObject) {
        if (command.getCommand() == null || command.getCommand().isBlank()) {
            throw new BadRequestException("Missing command");
        }

        if (userRole != UserRole.END_USER) {
            throw new UnauthorizedException("Only users can invoke commands");
        }

        String generatedId = UUID.randomUUID().toString();
        command.setCommandId(new CommandID(generatedId, this.springApplicationName));
        command.setInvocationTimestamp(LocalDateTime.now().toString());

        if (command.getCommandAttributes() == null) {
            command.setCommandAttributes(new HashMap<>());
        }
        if (command.getTargetObject() == null) {
            command.setTargetObject(new ObjectID("None"));
        }
        if (command.getInvokedBy() == null) {
            command.setInvokedBy(new UserID("None"));
        }

        commandActionExecutor.execute(command.getCommand(), targetObject, command.getCommandAttributes());

        CommandEntity entity = this.commandConverter.toEntity(command);
        entity.setCommandID(generatedId);
        return this.commandConverter.toBoundary(this.commandRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CommandBoundary> getById(String id) {
        return commandRepository.findById(id)
                .map(commandConverter::toBoundary);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommandBoundary> getAll(UserRole userRole, int size, int page) {
        if (userRole != UserRole.ADMIN) {
            throw new UnauthorizedException("Only admin can get all commands");
        }
        Pageable pageable = PageRequest.of(page, size, Direction.ASC, "messageTimestamp", "id");
        return this.commandRepository.findAll(pageable)
                .stream()
                .map(commandConverter::toBoundary)
                .toList();
    }

    @Override
    @Transactional
    public void update(String id, CommandBoundary update) {
        throw new MethodNotAllowedException("Updating a command is not supported");
    }

    @Override
    @Transactional
    public void deleteById(String id) {
        this.commandRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void cleanUp(UserRole userRole) {
        if (userRole != UserRole.ADMIN) {
            throw new UnauthorizedException("Only admin can clean up");
        }
        this.commandRepository.deleteAll();
    }
}
