package com.ie23s.telegram.botrunner.plugins.randomreaction.listeners;

import com.ie23s.telegram.botrunner.events.TelegramTextMessageReceivedEvent;
import com.ie23s.telegram.botrunner.plugins.randomreaction.ReactionsProperties;
import com.ie23s.telegram.botrunner.plugins.randomreaction.events.NeededReactionToMessageEvent;
import com.ie23s.telegram.botrunner.plugins.randomreaction.services.OpenAiAssistantReactionService;
import org.apache.logging.log4j.LogManager;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.groupadministration.GetChat;
import org.telegram.telegrambots.meta.api.methods.reactions.SetMessageReaction;
import org.telegram.telegrambots.meta.api.objects.chat.ChatFullInfo;
import org.telegram.telegrambots.meta.api.objects.reactions.ReactionType;
import org.telegram.telegrambots.meta.api.objects.reactions.ReactionTypeEmoji;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class RandomReaction {
    private static final List<String> ALL = List.of(
            "👍", "👎", "❤", "🔥", "🥰", "👏", "😁", "🤔", "🤯", "😱", "🤬", "😢", "🎉", "🤩", "🤮", "💩", "🙏", "👌", "🕊", "🤡",
            "🥱", "🥴", "😍", "🐳", "❤‍🔥", "🌚", "🌭", "💯", "🤣", "⚡", "🍌", "🏆", "💔", "🤨", "😐", "🍓", "🍾", "💋", "🖕",
            "😈", "😴", "😭", "🤓", "👻", "👨‍💻", "👀", "🎃", "🙈", "😇", "😨", "🤝", "✍", "🤗", "🫡", "🎅", "🎄", "☃", "💅",
            "🤪", "🗿", "🆒", "💘", "🙉", "🦄", "😘", "💊", "🙊", "😎", "👾", "🤷‍♂", "🤷", "🤷‍♀", "😡"
    );
    private final TelegramClient telegramClient;
    private final ApplicationEventPublisher eventPublisher;
    private final OpenAiAssistantReactionService reactionService;
    private final ReactionsProperties reactionsProperties;


    public RandomReaction(TelegramClient telegramClient, ApplicationEventPublisher eventPublisher, OpenAiAssistantReactionService reactionervice, ReactionsProperties reactionsProperties) {
        this.telegramClient = telegramClient;
        this.eventPublisher = eventPublisher;
        this.reactionService = reactionervice;
        this.reactionsProperties = reactionsProperties;
    }

    @EventListener
    public void onMessage(TelegramTextMessageReceivedEvent event) {
        if (reactionsProperties.isEnabled()
                && !event.messageData().isRemoved()
                && ThreadLocalRandom.current().nextDouble() < reactionsProperties.getProbability()) {
            eventPublisher.publishEvent(new NeededReactionToMessageEvent(event.messageData()));
        }
    }

    @EventListener
    public void onNeedReaction(NeededReactionToMessageEvent event) {
        long chatId = event.messageData().getMessage().getChatId();
        ChatFullInfo chatFullInfo;
        try {
            chatFullInfo = getChatFullInfo(chatId);
        } catch (TelegramApiException e) {
            LogManager.getLogger().warn(e);
            return;
        }

        List<ReactionType> reactionTypes =
                chatFullInfo.getAvailableReactions();

        List<String> reactionStrings;

        if (reactionTypes != null) {
            reactionStrings = new ArrayList<>();

            reactionTypes.forEach(reactionType -> reactionStrings.add(reactionType.getType()));
        } else {
            reactionStrings = ALL;
        }

        if (reactionStrings.isEmpty()) {
            return;
        }

        String reaction = null;
        if (reactionsProperties.isAiUsing()) {
            reaction = reactionService.checkText(event.messageData().getMessage().getText(), reactionStrings)
                    .reaction();
        } else {
            reaction = getRandomReaction(reactionStrings);
        }

        if (reaction == null || reaction.isEmpty()) {
            reaction = getRandomReaction(reactionStrings);
        }

        SetMessageReaction req = SetMessageReaction.builder()
                .chatId(chatId)
                .messageId(event.messageData().getMessage().getMessageId())
                .reactionTypes(List.of(
                        ReactionTypeEmoji.builder()
                                .emoji(reaction)
                                .build()
                ))
                .build();

        try {
            telegramClient.execute(req);
        } catch (TelegramApiException e) {
            LogManager.getLogger().warn(e);
        }
    }

    private String getRandomReaction(List<String> reactions) {
        return reactions.get(ThreadLocalRandom.current().nextInt(reactions.size()));
    }

    private ChatFullInfo getChatFullInfo(long chatId)
            throws TelegramApiException {

        GetChat req = GetChat.builder()
                .chatId(chatId) // или .chatId(String.valueOf(chatId))
                .build();

        return telegramClient.execute(req);
    }
}
