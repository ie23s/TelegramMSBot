package com.ie23s.telegram.botrunner.plugins.commands.entities;

import com.ie23s.telegram.botrunner.plugins.commands.utils.CmdParser;
import com.ie23s.telegram.botrunner.plugins.db.entities.MessageData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public abstract class ACommandRunner {
    private final RegisteredCommand command;
    private final CmdParser.Parsed parsed;
    private final MessageData messageData;
    private final TelegramClient telegramClient;

    Logger logger = LogManager.getLogger();
    private SendMessage message;

    public ACommandRunner(RegisteredCommand command, CmdParser.Parsed parsed, MessageData messageData, TelegramClient telegramClient) {
        this.command = command;
        this.parsed = parsed;
        this.messageData = messageData;
        this.telegramClient = telegramClient;
    }

    public RegisteredCommand getCommand() {
        return command;
    }

    public CmdParser.Parsed getParsed() {
        return parsed;
    }

    public MessageData getMessageData() {
        return messageData;
    }

    public TelegramClient getTelegramClient() {
        return telegramClient;
    }

    public boolean removeUserMessage() {

        DeleteMessage deleteMessage = DeleteMessage.builder()
                .messageId(getMessageData().getMessage().getMessageId())
                .chatId(messageData.getChat().getChatId())
                .build();
        try {
            getTelegramClient().execute(deleteMessage);
        } catch (TelegramApiException e) {
            logger.info(e);
            return false;
        }

        return true;
    }

    public boolean sendMessage() {
        if (message == null)
            return false;
        try {
            getTelegramClient().execute(this.message);
        } catch (TelegramApiException e) {
            logger.info(e);
            return false;
        }

        return true;
    }

    public void setMessage(SendMessage message) {
        this.message = message;
    }

    public abstract void RunCommand() throws TelegramApiException;
}
