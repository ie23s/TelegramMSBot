package com.ie23s.telegram.botrunner.plugins.db.commands;


import com.ie23s.telegram.botrunner.plugins.commands.entities.ACommandRunner;
import com.ie23s.telegram.botrunner.plugins.commands.entities.RegisteredCommand;
import com.ie23s.telegram.botrunner.plugins.commands.utils.CmdParser;
import com.ie23s.telegram.botrunner.plugins.db.entities.Chat;
import com.ie23s.telegram.botrunner.plugins.db.entities.ChatUser;
import com.ie23s.telegram.botrunner.plugins.db.entities.ChatUserParam;
import com.ie23s.telegram.botrunner.plugins.db.entities.MessageData;
import com.ie23s.telegram.botrunner.plugins.db.services.ChatUserParamsService;
import com.ie23s.telegram.botrunner.plugins.db.services.ChatUserService;
import com.ie23s.telegram.botrunner.services.LangService;
import com.ie23s.telegram.botrunner.utils.MarkdownUtils;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class SetRole extends ACommandRunner {

    private final ChatUserService chatUserService;
    private final ChatUserParamsService chatUserParamsService;
    private final LangService lang;

    public SetRole(RegisteredCommand command, CmdParser.Parsed parsed, MessageData messageData,
                     TelegramClient telegramClient) {
        super(command, parsed, messageData, telegramClient);
        this.chatUserService = command.context().getBean(ChatUserService.class);
        this.chatUserParamsService = command.context().getBean(ChatUserParamsService.class);
        this.lang = command.context().getBean(LangService.class);
    }

    @Override
    public void RunCommand() {
        String langCode = getMessageData().getChat().getLang();

        String message = null;

        if (!getMessageData().getMessage().isReply()) {
            message = lang.t(langCode, "db.need_reply");
        }
        if (getParsed().args.isEmpty() && !getParsed().args.get(0).equals("user") && !getParsed().args.get(0).equals("admin")) {
            message = lang.t(langCode, "db.need_role");
        }

        ChatUser user = null;

        if (message == null && getMessageData().getMessage().isReply()) {
            if(getMessageData().getMessage().getReplyToMessage().getFrom().getIsBot()) {
                message = lang.t(langCode, "db.bot_restricted");
            } else {
                long userId = getMessageData().getMessage().getReplyToMessage().getFrom().getId();
                user = chatUserService.get(getMessageData().getChat().getChatId(), userId).block();
            }
        }
        if(user != null) {
            if (!getParsed().args.get(0).equals("user")) {
                message = lang.t(langCode, "db.user_set_user");
                user.getParam("db.role").setParam("user");
            } else {
                message = lang.t(langCode, "db.user_set_admin");
                user.getParam("db.role").setParam("admin");
            }
            chatUserParamsService.saveOnly(user.getParam("db.role"));
        }

        message = MarkdownUtils.sterilizeMarkdown(message);

        if (user != null) {
            message = String.format(message, user.getMention());
        }

        setMessage(SendMessage.builder()
                .chatId(getMessageData().getChat().getChatId().toString())
                .text(message)
                .parseMode(ParseMode.MARKDOWNV2)
                .build());
    }
}