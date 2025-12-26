package com.ie23s.telegram.botrunner.plugins.commands.commnds;

import com.ie23s.telegram.botrunner.db.entities.MessageData;
import com.ie23s.telegram.botrunner.plugins.commands.entities.ACommandRunner;
import com.ie23s.telegram.botrunner.plugins.commands.entities.RegisteredCommand;
import com.ie23s.telegram.botrunner.plugins.commands.utils.CmdParser;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class Ping extends ACommandRunner {

    public Ping(RegisteredCommand command, CmdParser.Parsed parsed, MessageData messageData, TelegramClient telegramClient) {
        super(command, parsed, messageData, telegramClient);
    }

    @Override
    public void RunCommand() {

        InlineKeyboardMarkup kb = InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(
                        InlineKeyboardButton.builder()
                                .text("✅ OK")
                                .callbackData("btn_ok")
                                .build(),
                        InlineKeyboardButton.builder()
                                .text("❌ Cancel")
                                .callbackData("btn_cancel")
                                .build()
                ))
                .keyboardRow(new InlineKeyboardRow(
                        InlineKeyboardButton.builder()
                                .text("🌐 Open site")
                                .url("https://example.com")
                                .build()
                ))
                .build();

        SendMessage msg = SendMessage.builder()
                .chatId(getMessageData().getChat().getChatId().toString())
                .text("Pong!")
                .replyMarkup(kb)
                .build();


        super.setMessage(msg);
    }
}
