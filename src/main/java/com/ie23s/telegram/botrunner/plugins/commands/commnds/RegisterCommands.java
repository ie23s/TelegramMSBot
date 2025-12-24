package com.ie23s.telegram.botrunner.plugins.commands.commnds;

import com.ie23s.telegram.botrunner.plugins.commands.entities.Command;
import com.ie23s.telegram.botrunner.plugins.commands.events.CommandRegistrationEvent;
import com.ie23s.telegram.botrunner.plugins.permissions.entities.Permission;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class RegisterCommands {
    @EventListener
    public void onCommandRegistration(CommandRegistrationEvent commandRegistrationEvent) throws Exception {

        commandRegistrationEvent.commandsService().registerCommand(
                new Command("/ping", new String[]{"ping"}, new Permission("commands.ping"), Ping.class,
                        true)
        );
    }
}
