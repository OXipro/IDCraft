package com.oxipro.idcraft.plugin.velocity.authservers;

import com.oxipro.idcraft.plugin.velocity.IDCraftVelocityPlugin;
import com.oxipro.idcraft.plugin.velocity.authservers.loadbalancer.ILoadBalancer;
import com.oxipro.idcraft.plugin.velocity.authservers.loadbalancer.LeastPlayersLoadBalancer;
import com.oxipro.idcraft.plugin.velocity.authservers.loadbalancer.NoneLoadBalancer;
import com.oxipro.idcraft.plugin.velocity.authservers.loadbalancer.OptimalChoiceLoadBalancer;
import com.oxipro.idcraft.plugin.velocity.authservers.loadbalancer.RoundRobinLoadBalancer;
import com.oxipro.idcraft.plugin.velocity.configuration.paths.MainConfigPaths;
import com.oxipro.idcraft.plugin.velocity.support.optimalchoice.OptimalChoiceDirectory;
import com.velocitypowered.api.proxy.server.RegisteredServer;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class AuthServersManager {

    private final IDCraftVelocityPlugin plugin;
    private final OptimalChoiceDirectory directory;
    private final List<RegisteredServer> authServers = new CopyOnWriteArrayList<>();

    private final LoadBalancerType loadBalancerType;
    private final ILoadBalancer loadBalancer;
    private final AuthServersProviders mode;

    public AuthServersManager(IDCraftVelocityPlugin plugin, OptimalChoiceDirectory directory) {
        this.plugin = plugin;
        this.directory = directory;

        this.loadBalancerType = LoadBalancerType.fromString(
                plugin.getConfigManager().getMain().getString(MainConfigPaths.AUTH_SERVERS_LB));
        this.loadBalancer = createLoadBalancer(loadBalancerType);

        this.mode = AuthServersProviders.fromString(
                plugin.getConfigManager().getMain().getString(MainConfigPaths.AUTH_SERVERS_PROVIDER));
    }

    public void init() {
        authServers.clear();

        switch (mode) {
            case OPTIMAL_CHOICE, SHULKER -> authServers.addAll(directory.serversByTag(authTag()));
            case CONFIG -> initConfig();
        }
    }

    private void initConfig() {
        List<String> configuredNames = plugin.getConfigManager().getMain()
                .getStringList(MainConfigPaths.AUTH_SERVERS_CONFIG);

        for (String name : configuredNames) {
            plugin.getProxyServer().getServer(name).ifPresent(authServers::add);
        }
    }

    public RegisteredServer pickServer() {
        if (mode != AuthServersProviders.CONFIG) {
            init();
        }
        List<RegisteredServer> snapshot = List.copyOf(authServers);

        if (snapshot.isEmpty()) {
            return null;
        }
        if (snapshot.size() == 1) {
            return snapshot.getFirst();
        }
        return loadBalancer.pickServer(snapshot);
    }

    public List<RegisteredServer> getAuthServers() {
        if (mode != AuthServersProviders.CONFIG) {
            init();
        }
        return Collections.unmodifiableList(authServers);
    }

    public AuthServersProviders getProvider() {
        return mode;
    }

    public LoadBalancerType getLoadBalancerType() {
        return loadBalancerType;
    }

    public ILoadBalancer getLoadBalancer() {
        return loadBalancer;
    }

    public boolean isAuthServer(RegisteredServer server) {
        return server != null && isAuthServer(server.getServerInfo().getName());
    }

    public boolean isAuthServer(String name) {
        if (name == null) {
            return false;
        }
        for (RegisteredServer server : getAuthServers()) {
            if (server.getServerInfo().getName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    public String authTag() {
        String tag = plugin.getConfigManager().getMain().getString(MainConfigPaths.AUTH_SERVERS_TAG);
        if (tag == null || tag.isBlank()) {
            tag = plugin.getConfigManager().getMain().getString(MainConfigPaths.AUTH_SERVERS_SHULKER_TAG);
        }
        return tag;
    }

    private ILoadBalancer createLoadBalancer(LoadBalancerType type) {
        return switch (type) {
            case NONE -> new NoneLoadBalancer();
            case ROUND_ROBIN -> new RoundRobinLoadBalancer();
            case LEAST_PLAYERS -> new LeastPlayersLoadBalancer();
            case OPTIMAL_CHOICE -> new OptimalChoiceLoadBalancer(directory, authTag());
        };
    }
}
