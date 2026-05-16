package org.natth.octopuschat.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import org.natth.octopuschat.velocity.managers.VelocityNickManager;
import org.natth.octopuschat.velocity.messaging.VelocityChannelListener;
import org.natth.octopuschat.velocity.listeners.VelocityPlayerListener;
import org.slf4j.Logger;

@Plugin(
        id = "octopuschat",
        name = "OctopusChat",
        version = "1.0",
        description = "Maneja Nicks en red",
        authors = {"natth"}
)
public class OctopusChatVelocity {

    private final ProxyServer server;
    private final Logger logger;
    private VelocityNickManager nickManager;

    public static final MinecraftChannelIdentifier CHANNEL = MinecraftChannelIdentifier.from("octopuschat:channel");

    @Inject
    public OctopusChatVelocity(ProxyServer server, Logger logger) {
        this.server = server;
        this.logger = logger;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        this.nickManager = new VelocityNickManager();

        server.getChannelRegistrar().register(CHANNEL);
        
        server.getEventManager().register(this, new VelocityChannelListener(this));
        server.getEventManager().register(this, new VelocityPlayerListener(this));

        logger.info("OctopusChat (Velocity Module) Enabled!");
    }

    public ProxyServer getServer() {
        return server;
    }

    public Logger getLogger() {
        return logger;
    }

    public VelocityNickManager getNickManager() {
        return nickManager;
    }
}
