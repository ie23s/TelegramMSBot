package com.ie23s.telegram.botrunner.plugins.commands.events;

public record CommandRegistrationEvent(
        com.ie23s.telegram.botrunner.plugins.commands.services.CommandsService commandsService) {
}
