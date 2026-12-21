package com.oxipro.idcraft.plugin.velocity.authservers;

public enum AuthServersProviders {
    CONFIG,
    OPTIMAL_CHOICE,
    SHULKER;

    public static AuthServersProviders fromString(String value) {
        if (value == null) {
            return CONFIG;
        }
        try {
            AuthServersProviders provider = AuthServersProviders.valueOf(value.trim().toUpperCase());
            return provider == SHULKER ? OPTIMAL_CHOICE : provider;
        } catch (IllegalArgumentException e) {
            return CONFIG;
        }
    }
}
