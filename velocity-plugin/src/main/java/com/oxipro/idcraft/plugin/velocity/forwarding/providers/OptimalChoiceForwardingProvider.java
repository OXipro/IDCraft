package com.oxipro.idcraft.plugin.velocity.forwarding.providers;

import com.oxipro.idcraft.api.auth.PlayerAuthType;
import com.oxipro.idcraft.plugin.velocity.IDCraftVelocityPlugin;
import com.oxipro.idcraft.plugin.velocity.forwarding.IForwardingProvider;
import com.oxipro.idcraft.plugin.velocity.language.LanguagePaths;
import com.oxipro.idcraft.plugin.velocity.support.optimalchoice.OptimalChoiceDirectory;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;

public class OptimalChoiceForwardingProvider implements IForwardingProvider {

    private static final String LOBBY_TAG = "lobby";

    private final IDCraftVelocityPlugin plugin;
    private final OptimalChoiceDirectory directory;
    private final VelocityReplicationForwardingProvider fallback;

    public OptimalChoiceForwardingProvider(IDCraftVelocityPlugin plugin, OptimalChoiceDirectory directory) {
        this.plugin = plugin;
        this.directory = directory;
        this.fallback = new VelocityReplicationForwardingProvider(plugin);
    }

    @Override
    public void handleInitialChoice(PlayerChooseInitialServerEvent event, PlayerAuthType authType) {
        RegisteredServer target = directory.chooseByTag(event.getPlayer().getUniqueId(), LOBBY_TAG);
        if (target != null) {
            event.setInitialServer(target);
            return;
        }
        fallback.handleInitialChoice(event, authType);
    }

    @Override
    public void handlePostAuth(Player player, String fromServer, PlayerAuthType authType) {
        RegisteredServer target = directory.chooseByTag(player.getUniqueId(), LOBBY_TAG);
        if (target == null) {
            player.disconnect(plugin.getMessageUtil().message(player, LanguagePaths.ERROR_NO_AVAILABLE_SERVER));
            return;
        }
        player.createConnectionRequest(target).fireAndForget();
    }
}
