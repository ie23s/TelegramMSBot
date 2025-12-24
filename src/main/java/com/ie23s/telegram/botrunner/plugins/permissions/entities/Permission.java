package com.ie23s.telegram.botrunner.plugins.permissions.entities;

import java.util.Objects;

public record Permission(String name) {
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null)
            return false;

        if (getClass() == o.getClass()) {
            Permission that = (Permission) o;
            return Objects.equals(name, that.name);
        }

        if (o instanceof String) {
            String that = (String) o;
            return that.equals(name);
        }

        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
