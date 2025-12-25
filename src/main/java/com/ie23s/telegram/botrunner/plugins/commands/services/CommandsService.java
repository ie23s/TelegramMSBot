package com.ie23s.telegram.botrunner.plugins.commands.services;

import com.ie23s.telegram.botrunner.plugins.commands.entities.ACommandRunner;
import com.ie23s.telegram.botrunner.plugins.commands.entities.Command;
import com.ie23s.telegram.botrunner.plugins.commands.entities.RegisteredCommand;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.HashMap;

@Service
public class CommandsService {
    private final HashMap<String, RegisteredCommand> commandHashMap;
    private final ApplicationContext applicationContext;

    private final Logger log = LogManager.getLogger();

    public CommandsService(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
        this.commandHashMap = new HashMap<>();
    }

    public void registerCommand(Command command) throws Exception {

        if (findCommand(command) != null)
            throw new Exception("Command " + command.command() + " is already registered!");

        boolean isNeededRunner = ACommandRunner.class.isAssignableFrom(command.aClass());

        if (!isNeededRunner) {
            throw new Exception("Missing ACommandRunner on " + command.aClass().getName());
        }
        Class<? extends ACommandRunner> runnerClass = command.aClass().asSubclass(ACommandRunner.class);

        commandHashMap.put(command.command().toLowerCase(),
                new RegisteredCommand(command.command(), command.permission(), runnerClass,
                        command.remove(), applicationContext));
        for (String alias :
                command.aliases()) {
            commandHashMap.put(alias.toLowerCase(),
                    new RegisteredCommand(alias, command.permission(), runnerClass, command.remove(), applicationContext));

        }
        log.info("Command " + command.command() + " is registered.");
    }

    public RegisteredCommand findCommand(RegisteredCommand command) {
        return commandHashMap.get(command.command().toLowerCase());
    }

    public RegisteredCommand findCommand(Command command) {
        String name = command.command().toLowerCase();
        if (commandHashMap.containsKey(name)) {
            return commandHashMap.get(name);
        }
        for (String aName :
                command.aliases()) {
            aName = aName.toLowerCase();
            if (commandHashMap.containsKey(aName)) {
                return commandHashMap.get(aName);
            }
        }
        return null;
    }

    public RegisteredCommand findCommand(String command) {
        return commandHashMap.get(command.toLowerCase());
    }
}
