package com.ie23s.telegram.botrunner.listeners;

import com.ie23s.telegram.botrunner.events.TelegramMessageReceivedEvent;
import com.ie23s.telegram.botrunner.events.TelegramUpdateReceivedEvent;
import com.ie23s.telegram.botrunner.utils.AsyncEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class UpdateToMessageListener {

    private final AsyncEventPublisher publisher;

    public UpdateToMessageListener(AsyncEventPublisher publisher) {
        this.publisher = publisher;
    }

    @EventListener
    public void onUpdate(TelegramUpdateReceivedEvent event) {
        var update = event.update();
        if (update == null || !update.hasMessage()) {
            return;
        }

        publisher.publishAsync(new TelegramMessageReceivedEvent(update.getMessage()));
    }
}
