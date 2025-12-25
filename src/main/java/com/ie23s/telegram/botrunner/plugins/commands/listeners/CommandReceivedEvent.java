package com.ie23s.telegram.botrunner.plugins.commands.listeners;

import com.ie23s.telegram.botrunner.events.TelegramTextMessageReceivedEvent;
import com.ie23s.telegram.botrunner.plugins.commands.entities.ACommandRunner;
import com.ie23s.telegram.botrunner.plugins.commands.entities.RegisteredCommand;
import com.ie23s.telegram.botrunner.plugins.commands.services.CommandsService;
import com.ie23s.telegram.botrunner.plugins.commands.utils.CmdParser;
import com.ie23s.telegram.botrunner.plugins.db.entities.MessageData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;


@Component
public class CommandReceivedEvent {
    private final CommandsService commandsService;
    private final TelegramClient telegramClient;

    private final Logger log = LogManager.getLogger();

    public CommandReceivedEvent(CommandsService commandsService, TelegramClient telegramClient) {
        this.commandsService = commandsService;
        this.telegramClient = telegramClient;
    }

    @Order(0)
    @EventListener
    public void onText(TelegramTextMessageReceivedEvent event) throws TelegramApiException {
        CmdParser.Parsed parsed = CmdParser.splitCommandAndArgs(event.text());
        String cmd = parsed.command;
        boolean hasSlash = cmd.startsWith("/");

        boolean known = commandsService.findCommand(event.text().trim().toLowerCase()) != null;
        boolean knownSlashCmd = hasSlash && commandsService.findCommand(cmd) != null;

        if (!known && !knownSlashCmd) {
            return;
        }
        log.debug(commandsService.findCommand(event.text().toLowerCase().trim()));

        event.cancel();

        //TODO message
        if (!event.messageData().getChatUser().getParam("chat.db.role", "user").getString()
                .equalsIgnoreCase("admin")
                && !event.messageData().getChatUser().getParam("global.role", "user").getString()
                .equalsIgnoreCase("owner"))
            return;

        RegisteredCommand registeredCommand = commandsService.findCommand(parsed.command);
        ACommandRunner runner;
        try {

            Class<? extends ACommandRunner> cls = registeredCommand.aClass();

            Constructor<? extends ACommandRunner> ctor = cls.getDeclaredConstructor(
                    RegisteredCommand.class,
                    CmdParser.Parsed.class,
                    MessageData.class,
                    TelegramClient.class
            );

            ctor.setAccessible(true); // Allows calling protected/package-private constructors

            runner = ctor.newInstance(
                    registeredCommand,
                    parsed,
                    event.messageData(),
                    telegramClient
            );
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                 NoSuchMethodException e) {
            log.warn(e);
            return;
        }
        runner.RunCommand();

        if (registeredCommand.remove())
            runner.removeUserMessage();

        runner.sendMessage();
    }
}
