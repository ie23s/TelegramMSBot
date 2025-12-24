package com.ie23s.telegram.botrunner.plugins.commands.entities;

import com.ie23s.telegram.botrunner.plugins.permissions.entities.Permission;

public record Command(String command, String[] aliases, Permission permission, Class<?> aClass, boolean remove) {
}
