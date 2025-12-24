package com.ie23s.telegram.botrunner.plugins.moderation.commands;

import com.ie23s.telegram.botrunner.plugins.commands.commnds.Ping;
import com.ie23s.telegram.botrunner.plugins.commands.entities.Command;
import com.ie23s.telegram.botrunner.plugins.commands.events.CommandRegistrationEvent;
import com.ie23s.telegram.botrunner.plugins.permissions.entities.Permission;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class RegisterModerationCommands {
    @EventListener
    public void onCommandRegistration(CommandRegistrationEvent commandRegistrationEvent) throws Exception {

        commandRegistrationEvent.commandsService().registerCommand(
                new Command("/moderate", new String[]{}, new Permission("moderation.enable"), Moderate.class,
                        true)
        );
        commandRegistrationEvent.commandsService().registerCommand(
                new Command("/unmoderate", new String[]{}, new Permission("moderation.disable"), Unmoderate.class,
                        true)
        );
    }
}
