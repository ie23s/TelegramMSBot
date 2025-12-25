package com.ie23s.telegram.botrunner.plugins.randomreaction.events;

import com.ie23s.telegram.botrunner.plugins.db.entities.MessageData;

public record NeededReactionToMessageEvent(MessageData messageData) {

}
