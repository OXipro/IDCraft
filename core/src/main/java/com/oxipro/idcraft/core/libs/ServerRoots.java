package com.oxipro.idcraft.core.libs;

import java.nio.file.Path;

public final class ServerRoots {

    private ServerRoots() {
    }

    public static Path fromPluginData(Path pluginData) {
        Path dataFolder = pluginData.toAbsolutePath().normalize();
        Path pluginsDir = dataFolder.getParent();
        if (pluginsDir == null) {
            return dataFolder;
        }
        Path serverRoot = pluginsDir.getParent();
        return serverRoot != null ? serverRoot : pluginsDir;
    }

    public static Path workingDirectory() {
        return Path.of("").toAbsolutePath().normalize();
    }
}
