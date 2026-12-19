package com.oxipro.idcraft.plugin.velocity.libs;

import com.oxipro.idcraft.core.libs.ServerRoots;
import com.oxipro.idcraft.plugin.velocity.IDCraftVelocityPlugin;
import com.velocitypowered.api.plugin.PluginManager;
import net.byteflux.libby.LibraryManager;
import net.byteflux.libby.logging.adapters.VelocityLogAdapter;
import org.slf4j.Logger;

import java.nio.file.Path;

public final class ServerRootLibraryManager extends LibraryManager {

    private final PluginManager pluginManager;
    private final IDCraftVelocityPlugin plugin;

    public ServerRootLibraryManager(
            Logger logger,
            Path pluginData,
            PluginManager pluginManager,
            IDCraftVelocityPlugin plugin
    ) {
        super(new VelocityLogAdapter(logger), ServerRoots.fromPluginData(pluginData), "libs");
        this.pluginManager = pluginManager;
        this.plugin = plugin;
    }

    @Override
    protected void addToClasspath(Path file) {
        pluginManager.addToClasspath(plugin, file);
    }
}
