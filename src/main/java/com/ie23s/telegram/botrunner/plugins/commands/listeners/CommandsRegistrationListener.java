package com.ie23s.telegram.botrunner.plugins.commands.listeners;

import com.ie23s.telegram.botrunner.plugins.commands.events.CommandRegistrationEvent;
import com.ie23s.telegram.botrunner.plugins.commands.services.CommandsService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class CommandsRegistrationListener {

    private final CommandsService commandsService;
    private final ApplicationEventPublisher publisher;

    public CommandsRegistrationListener(CommandsService commandsService, ApplicationEventPublisher publisher) {
        this.commandsService = commandsService;
        this.publisher = publisher;
    }


    @EventListener(ApplicationReadyEvent.class)
    public void ApplicationRunner() {
        publisher.publishEvent(new CommandRegistrationEvent(commandsService));
    }
}
