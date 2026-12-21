package com.oxipro.idcraft.plugin.velocity.support.optimalchoice;

import com.oxipro.optimalchoice.api.ChoiceHost;
import com.oxipro.optimalchoice.api.ChoiceRequest;
import com.oxipro.optimalchoice.api.ChoiceService;
import com.oxipro.optimalchoice.api.GroupSettings;
import com.oxipro.optimalchoice.api.ServerSnapshot;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class OptimalChoiceDirectory {

    private final ProxyServer proxy;
    private final Logger logger;
    private ChoiceService choice;

    public OptimalChoiceDirectory(ProxyServer proxy, Logger logger) {
        this.proxy = proxy;
        this.logger = logger;
    }

    public void resolve() {
        this.choice = findChoice();
        if (this.choice == null) {
            logger.warn("Optimal Choice is not available. IDCraft will fall back to local load balancing.");
        } else {
            logger.info("Optimal Choice service resolved");
        }
    }

    public boolean available() {
        return choice != null;
    }

    public List<RegisteredServer> serversByTag(String tag) {
        if (choice == null || tag == null || tag.isBlank()) {
            return List.of();
        }
        List<RegisteredServer> servers = new ArrayList<>();
        for (ServerSnapshot snapshot : choice.serversByTag(tag)) {
            proxy.getServer(snapshot.name()).ifPresent(servers::add);
        }
        return servers;
    }

    public RegisteredServer chooseByTag(UUID playerId, String tag) {
        if (choice == null || tag == null || tag.isBlank()) {
            return null;
        }
        GroupSettings group = choice.groupByTag(tag);
        if (group == null) {
            return null;
        }
        return chooseGroup(playerId, group.id());
    }

    public RegisteredServer chooseGroup(UUID playerId, String groupId) {
        if (choice == null || playerId == null || groupId == null || groupId.isBlank()) {
            return null;
        }
        var decision = choice.choose(new ChoiceRequest(playerId, groupId, null, List.of()));
        String serverName = decision.serverFor(playerId);
        if (!decision.succeeded() || serverName == null) {
            return null;
        }
        choice.remember(decision.groupId(), playerId, serverName);
        return proxy.getServer(serverName).orElse(null);
    }

    private ChoiceService findChoice() {
        for (PluginContainer container : proxy.getPluginManager().getPlugins()) {
            Object instance = container.getInstance().orElse(null);
            if (instance instanceof ChoiceHost host) {
                ChoiceService found = host.choice();
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
