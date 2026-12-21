package com.oxipro.idcraft.plugin.velocity.authservers.loadbalancer;

import com.oxipro.idcraft.plugin.velocity.support.optimalchoice.OptimalChoiceDirectory;
import com.velocitypowered.api.proxy.server.RegisteredServer;

import java.util.List;

public class OptimalChoiceLoadBalancer implements ILoadBalancer {

    private final OptimalChoiceDirectory directory;
    private final String authTag;
    private final ILoadBalancer fallback = new LeastPlayersLoadBalancer();

    public OptimalChoiceLoadBalancer(OptimalChoiceDirectory directory, String authTag) {
        this.directory = directory;
        this.authTag = authTag;
    }

    @Override
    public RegisteredServer pickServer(List<RegisteredServer> servers) {
        if (servers.isEmpty()) {
            return null;
        }
        if (directory.available()) {
            List<RegisteredServer> ranked = directory.serversByTag(authTag);
            for (RegisteredServer candidate : ranked) {
                for (RegisteredServer server : servers) {
                    if (server.getServerInfo().getName().equalsIgnoreCase(candidate.getServerInfo().getName())) {
                        return server;
                    }
                }
            }
        }
        return fallback.pickServer(servers);
    }
}
