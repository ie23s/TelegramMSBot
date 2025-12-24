package com.ie23s.telegram.botrunner.plugins.db.commands;


import com.ie23s.telegram.botrunner.plugins.commands.entities.ACommandRunner;
import com.ie23s.telegram.botrunner.plugins.commands.entities.RegisteredCommand;
import com.ie23s.telegram.botrunner.plugins.commands.utils.CmdParser;
import com.ie23s.telegram.botrunner.plugins.db.entities.Chat;
import com.ie23s.telegram.botrunner.plugins.db.entities.MessageData;
import com.ie23s.telegram.botrunner.plugins.db.services.ChatService;
import com.ie23s.telegram.botrunner.services.LangService;
import com.ie23s.telegram.botrunner.utils.MarkdownUtils;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.ArrayList;

public class SetLang extends ACommandRunner {

    private final ChatService chatService;
    private final LangService lang;

    public SetLang(RegisteredCommand command, CmdParser.Parsed parsed, MessageData messageData,
                   TelegramClient telegramClient) {
        super(command, parsed, messageData, telegramClient);
        this.chatService = command.context().getBean(ChatService.class);
        this.lang = command.context().getBean(LangService.class);
    }

    @Override
    public void RunCommand() {
        String[] langCodes = {"en", "ru", "uk"};
        String langCode = getMessageData().getChat().getLang();

        String message = null;

        String newLangCode = null;
        if(getParsed().args.isEmpty()) {
            message = lang.t(langCode, "db.no_lang", String.join(",", langCodes));
        } else {

            for (String lc:
                    langCodes) {
                if(getParsed().args.get(0).equalsIgnoreCase(lc)) {
                    newLangCode = lc.toLowerCase();
                    break;
                }
            }
        }

        if(message == null) {
            if(newLangCode == null) {
                message = lang.t(langCode, "db.lang_not_found", getParsed().args.get(0),
                        String.join(", ", langCodes));
            } else {
                Chat chat = getMessageData().getChat();
                chat.setLang(newLangCode);
                chatService.updateParams(chat).subscribe();
                message = lang.t(newLangCode, "db.lang_set_up");
            }
        }
        message = MarkdownUtils.sterilizeMarkdown(message);

        setMessage(SendMessage.builder()
                .chatId(getMessageData().getChat().getChatId().toString())
                .text(message)
                .parseMode(ParseMode.MARKDOWNV2)
                .build());
    }
}