package com.ie23s.telegram.botrunner.plugins.permissions.entities;

public record Role(String id, String name, Permission[] permissions) {
    public boolean hasPermission(Permission permission) {
        for (Permission value : permissions) {
            if (value.equals(permission))
                return true;
        }
        return false;
    }

    public boolean hasPermission(String permission) {
        for (Permission value : permissions) {
            if (value.equals(permission))
                return true;
        }
        return false;
    }
}
