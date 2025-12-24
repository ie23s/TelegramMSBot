package com.ie23s.telegram.botrunner.listeners;

import com.ie23s.telegram.botrunner.events.TelegramReplyRequestedEvent;
import com.ie23s.telegram.botrunner.events.TelegramTextMessageReceivedEvent;
import com.ie23s.telegram.botrunner.utils.AsyncEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class TextToReplyListener {

    private final AsyncEventPublisher publisher;

    public TextToReplyListener(AsyncEventPublisher publisher) {
        this.publisher = publisher;
    }

    @EventListener
    public void onText(TelegramTextMessageReceivedEvent event) {

        if (event.replay() == null) {
            return;
        }

        publisher.publishAsync(new TelegramReplyRequestedEvent(event.chat().getId(), event.messageId(), event.replay(), event.isReplayToMessage()));
    }
}
