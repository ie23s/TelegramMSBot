package com.ie23s.telegram.botrunner.plugins.db.commands;

import com.ie23s.telegram.botrunner.plugins.commands.entities.Command;
import com.ie23s.telegram.botrunner.plugins.commands.events.CommandRegistrationEvent;
import com.ie23s.telegram.botrunner.plugins.moderation.commands.Moderate;
import com.ie23s.telegram.botrunner.plugins.moderation.commands.Unmoderate;
import com.ie23s.telegram.botrunner.plugins.permissions.entities.Permission;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class RegisterDbCommands {
    @EventListener
    public void onCommandRegistration(CommandRegistrationEvent commandRegistrationEvent) throws Exception {

        commandRegistrationEvent.commandsService().registerCommand(
                new Command("/pseudonym", new String[]{"/pseudo"}, new Permission("db.pseudonym"), Pseudonym.class,
                        true)
        );
        commandRegistrationEvent.commandsService().registerCommand(
                new Command("/setrole", new String[]{}, new Permission("db.setrole"), SetRole.class,
                        true)
        );
        commandRegistrationEvent.commandsService().registerCommand(
                new Command("/lang", new String[]{"/setlang"}, new Permission("db.lang"), SetLang.class,
                        true)
        );
    }
}
