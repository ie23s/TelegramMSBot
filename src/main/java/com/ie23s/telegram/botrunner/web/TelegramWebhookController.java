package com.ie23s.telegram.botrunner.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ie23s.telegram.botrunner.events.TelegramUpdateReceivedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.telegram.telegrambots.meta.api.objects.Update;

@RestController
@RequestMapping("/telegram")
public class TelegramWebhookController {

    private final ApplicationEventPublisher publisher;
    private final ObjectMapper jackson2 = new ObjectMapper(); // Jackson 2

    public TelegramWebhookController(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @PostMapping(value = "/webhook", consumes = "application/json")
    public ResponseEntity<Void> onUpdate(@RequestBody String body) throws Exception {
        Update update = jackson2.readValue(body, Update.class);
        publisher.publishEvent(new TelegramUpdateReceivedEvent(update));
        return ResponseEntity.ok().build();
    }
}
