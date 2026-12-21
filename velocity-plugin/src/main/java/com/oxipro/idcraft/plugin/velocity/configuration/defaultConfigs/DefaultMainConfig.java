package com.oxipro.idcraft.plugin.velocity.configuration.defaultConfigs;

import com.oxipro.cmu.configlang.standalone.config.ConfigFile;
import com.oxipro.idcraft.api.configuration.ConfigsType;
import com.oxipro.idcraft.core.configuration.defaultConfigs.CommonDefaultMainConfig;
import com.oxipro.idcraft.core.configuration.paths.CommonMainConfigPaths;
import com.oxipro.idcraft.plugin.velocity.IDCraftVelocityPlugin;
import com.oxipro.idcraft.plugin.velocity.configuration.paths.MainConfigPaths;

import java.io.File;
import java.util.List;

public class DefaultMainConfig extends ConfigFile {

    public DefaultMainConfig(IDCraftVelocityPlugin plugin) {
        super(
                new File(plugin.getPluginData().toFile(), ConfigsType.CONFIG.filePath),
                plugin.getResourceAsStream(ConfigsType.CONFIG.filePath)
        );
        setDefaults();
    }

    private void setDefaults() {
        CommonDefaultMainConfig.applyCommonDefaults(this);

        addDefault(CommonMainConfigPaths.SERVER_NAME_VALUE, "proxy-1");

        addDefault(MainConfigPaths.AUTH_SERVERS_LB, "NONE");
        addDefault(MainConfigPaths.AUTH_SERVERS_PROVIDER, "CONFIG");
        addDefault(MainConfigPaths.AUTH_SERVERS_TAG, "idcraft-auth");
        addDefault(MainConfigPaths.AUTH_SERVERS_SHULKER_TAG, "idcraft-auth");
        addDefault(MainConfigPaths.AUTH_SERVERS_CONFIG, List.of("idcraft-auth-1"));
        addDefault(MainConfigPaths.AUTH_SERVERS_DISABLE_TAB_COMPLETION_ENABLED, true);
        addDefault(MainConfigPaths.AUTH_SERVERS_DISABLE_TAB_COMPLETION_MODE, "ALL");

        addDefault(MainConfigPaths.FORWARDING_PREMIUM, "VELOCITY_REPLICATION");
        addDefault(MainConfigPaths.FORWARDING_FLOODGATE, "VELOCITY_REPLICATION");
        addDefault(MainConfigPaths.FORWARDING_CRACKS, "VELOCITY_REPLICATION");

        addDefault(MainConfigPaths.COMMANDS_AUTH_ENABLED, true);
        addDefault(MainConfigPaths.COMMANDS_AUTH_ALIASES, List.of("security"));
        addDefault(MainConfigPaths.COMMANDS_AUTH_PERMISSION, "idcraft.command.auth");
        addDefault(MainConfigPaths.COMMANDS_AUTH_COOLDOWN, 15);

        addDefault(MainConfigPaths.ACCOUNT_DESK_ENABLED, true);
        addDefault(MainConfigPaths.ACCOUNT_DESK_RETURN_PREVIOUS, true);
        addDefault(MainConfigPaths.ACCOUNT_DESK_LOCK, false);
        addDefault(MainConfigPaths.ACCOUNT_DESK_ALLOW_SKIPPED_AUTH, true);

        save(true);
    }
}
