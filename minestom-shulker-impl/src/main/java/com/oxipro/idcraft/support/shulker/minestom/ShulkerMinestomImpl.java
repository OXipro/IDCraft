package com.oxipro.idcraft.support.shulker.minestom;

import com.oxipro.optimalchoice.api.ChoiceService;
import io.shulkermc.server.minestom.ShulkerServerAgentMinestom;
import net.minestom.server.Auth;
import net.minestom.server.MinecraftServer;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Logger;

public class ShulkerMinestomImpl {

    private static final Logger LOGGER = Logger.getLogger("ShulkerMinestom");

    private MinecraftServer minecraftServer;
    private ShulkerServerAgentMinestom agent;
    private String bindHost = "0.0.0.0";
    private int bindPort = 25565;

    public void initServer() {
        if (!"true".equals(System.getenv("EXEC_DIRECTLY"))) {
            throw new IllegalStateException("EXEC_DIRECTLY=true is required when IDCraft runs under Shulker");
        }

        loadBind();
        Auth auth = loadAuth();
        minecraftServer = MinecraftServer.init(auth);
        agent = new ShulkerServerAgentMinestom(LOGGER);
        agent.startCluster();
        MinecraftServer.getSchedulerManager().buildShutdownTask(this::shutdown);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOGGER.info("Shutdown signal received, stopping cleanly");
            MinecraftServer.stopCleanly();
        }, "shulker-minestom-shutdown"));
    }

    public void start() {
        LOGGER.info("Starting server on address " + bindHost + ":" + bindPort);
        minecraftServer.start(bindHost, bindPort);
    }

    public void drain() {
        if (agent != null) {
            agent.drain();
        }
    }

    public void shutdown() {
        drain();
        if (agent != null) {
            agent.close();
            agent = null;
        }
    }

    public ChoiceService choice() {
        return agent == null ? null : agent.choice();
    }

    public MinecraftServer getMinecraftServer() {
        return minecraftServer;
    }

    private void loadBind() {
        Path propertiesFile = firstExisting("server.properties", "/data/server.properties", "/config/server.properties");
        if (propertiesFile == null) {
            return;
        }
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(propertiesFile)) {
            properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + propertiesFile, e);
        }
        bindHost = properties.getProperty("server-ip", bindHost);
        bindPort = Integer.parseInt(properties.getProperty("server-port", Integer.toString(bindPort)));
    }

    @SuppressWarnings("unchecked")
    private Auth loadAuth() {
        Path paperGlobal = firstExisting(
                "config/paper-global.yml",
                "/data/config/paper-global.yml",
                "/config/config/paper-global.yml"
        );
        if (paperGlobal == null) {
            LOGGER.warning("paper-global.yml is missing, using Velocity secret from CFG_VELOCITY_FORWARDING_SECRET");
            return new Auth.Velocity(requireSecret(System.getenv("CFG_VELOCITY_FORWARDING_SECRET")));
        }
        try (InputStream in = Files.newInputStream(paperGlobal)) {
            Map<String, Object> root = new Yaml().load(in);
            Map<String, Object> proxies = (Map<String, Object>) root.get("proxies");
            Map<String, Object> velocity = proxies == null ? null : (Map<String, Object>) proxies.get("velocity");
            boolean enabled = velocity != null && Boolean.TRUE.equals(velocity.get("enabled"));
            if (!enabled) {
                LOGGER.info("Velocity forwarding disabled, using Bungee auth");
                return new Auth.Bungee();
            }
            return new Auth.Velocity(requireSecret(resolveSecret(String.valueOf(velocity.get("secret")))));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + paperGlobal, e);
        }
    }

    private String resolveSecret(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.startsWith("${") && value.endsWith("}")) {
            return System.getenv(value.substring(2, value.length() - 1));
        }
        String fromEnv = System.getenv(value);
        return fromEnv != null ? fromEnv : value;
    }

    private String requireSecret(String secret) {
        if (secret == null || secret.isBlank() || "null".equals(secret)) {
            throw new IllegalStateException("Velocity forwarding secret is missing");
        }
        return secret;
    }

    private static Path firstExisting(String... candidates) {
        for (String candidate : candidates) {
            Path path = Path.of(candidate);
            if (Files.isRegularFile(path)) {
                return path;
            }
        }
        return null;
    }
}
