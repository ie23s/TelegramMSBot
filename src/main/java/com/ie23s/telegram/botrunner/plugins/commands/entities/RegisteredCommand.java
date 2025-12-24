package com.ie23s.telegram.botrunner.plugins.commands.entities;

import com.ie23s.telegram.botrunner.plugins.permissions.entities.Permission;
import org.springframework.context.ApplicationContext;

import java.util.HashMap;

public record RegisteredCommand(String command, Permission permission, Class<ACommandRunner> aClass, boolean remove,
                                ApplicationContext context) {
}
