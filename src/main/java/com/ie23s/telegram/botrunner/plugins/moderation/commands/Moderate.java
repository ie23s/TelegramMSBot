package com.ie23s.telegram.botrunner.plugins.moderation.commands;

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

public class Moderate extends ACommandRunner {

    private final ChatUserService chatUserService;
    private final ChatUserParamsService chatUserParamsService;
    private final LangService lang;

    public Moderate(RegisteredCommand command, CmdParser.Parsed parsed, MessageData messageData,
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

        if (!getMessageData().getChat().getModeration().equals(Chat.ModerationTypes.selected)) {
            message = lang.t(langCode, "moderation.chat_mode_invalid");
        }

        if (message == null && getParsed().args.isEmpty() && !getMessageData().getMessage().isReply()) {
            message = lang.t(langCode, "moderation.need_reply_or_nick");
        }

        ChatUser user = null;

        if (message == null && getMessageData().getMessage().isReply()) {
            if (getMessageData().getMessage().getReplyToMessage().getFrom().getIsBot()) {
                message = lang.t(langCode, "moderation.bot_cannot_block");
            } else {
                long userId = getMessageData().getMessage().getReplyToMessage().getFrom().getId();
                user = chatUserService.get(getMessageData().getChat().getChatId(), userId).block();
            }
        }

        if (message == null && !getParsed().args.isEmpty() && !getMessageData().getMessage().isReply()) {
            String nick = getParsed().args.get(0);
            user = chatUserService.getByNickname(getMessageData().getChat().getChatId(), nick).block();

            if (user == null) {
                message = lang.t(langCode, "moderation.user_not_found", nick);
            } else {
                getParsed().args.remove(0);
            }
        }

        if (message == null && user != null) {
            ChatUserParam moderated = (ChatUserParam) user.getParam("chat.moderation.moderated");
            ChatUserParam moderationMessage = (ChatUserParam) user.getParam("chat.moderation.message");

            String moderationMsg;
            if (getParsed().args.isEmpty()) {
                moderationMsg = lang.t(langCode, "moderation.default_message"); // must contain literal "{user}"
            } else {
                moderationMsg = String.join(" ", getParsed().args);
            }

            moderated.setValue(Boolean.toString(true));
            moderationMessage.setValue(moderationMsg);

            chatUserParamsService.saveOnly(moderated).subscribe();
            chatUserParamsService.saveOnly(moderationMessage).subscribe();

            message = lang.t(langCode, "moderation.enabled"); // contains %s for mention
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
