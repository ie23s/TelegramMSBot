package com.ie23s.telegram.botrunner.utils;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;

@Component
public class AsyncEventPublisher {

    private final ApplicationEventPublisher publisher;
    private final TaskExecutor telegramEventExecutor;

    public AsyncEventPublisher(ApplicationEventPublisher publisher, TaskExecutor telegramEventExecutor) {
        this.publisher = publisher;
        this.telegramEventExecutor = telegramEventExecutor;
    }

    public void publishAsync(Object event) {
        // Publish the whole event in one task to preserve @Order inside the chain
        telegramEventExecutor.execute(() -> publisher.publishEvent(event));
    }
}
