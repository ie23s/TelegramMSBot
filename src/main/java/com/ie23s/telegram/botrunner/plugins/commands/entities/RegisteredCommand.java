package com.ie23s.telegram.botrunner.plugins.commands.entities;

import com.ie23s.telegram.botrunner.plugins.permissions.entities.Permission;
import org.springframework.context.ApplicationContext;

public record RegisteredCommand(String command, Permission permission, Class<? extends ACommandRunner> aClass,
                                boolean remove,
                                ApplicationContext context) {
}
