package com.ie23s.telegram.botrunner.plugins.commands.commnds;

import com.ie23s.telegram.botrunner.plugins.commands.entities.ACommandRunner;
import com.ie23s.telegram.botrunner.plugins.commands.entities.RegisteredCommand;
import com.ie23s.telegram.botrunner.plugins.commands.utils.CmdParser;
import com.ie23s.telegram.botrunner.plugins.db.entities.MessageData;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class Ping extends ACommandRunner {

    public Ping(RegisteredCommand command, CmdParser.Parsed parsed, MessageData messageData, TelegramClient telegramClient) {
        super(command, parsed, messageData, telegramClient);
    }

    @Override
    public void RunCommand() {
        SendMessage msg = SendMessage.builder()
                .chatId(getMessageData().getChat().getChatId().toString())
                .text("Pong!")
                .build();

        super.setMessage(msg);
    }
}
