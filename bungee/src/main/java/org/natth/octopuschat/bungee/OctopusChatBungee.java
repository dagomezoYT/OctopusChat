package org.natth.octopuschat.bungee;

import net.md_5.bungee.api.plugin.Plugin;
import org.natth.octopuschat.bungee.managers.BungeeNickManager;
import org.natth.octopuschat.bungee.messaging.BungeeChannelListener;

public class OctopusChatBungee extends Plugin {

    private static OctopusChatBungee instance;
    private BungeeNickManager nickManager;

    @Override
    public void onEnable() {
        instance = this;
        this.nickManager = new BungeeNickManager();

        getProxy().registerChannel("octopuschat:channel");
        getProxy().getPluginManager().registerListener(this, new BungeeChannelListener(this));
        
        // Listeners for network join/switch to push nicks
        getProxy().getPluginManager().registerListener(this, new org.natth.octopuschat.bungee.listeners.BungeePlayerListener(this));

        getLogger().info("OctopusChat (Bungee Module) Enabled!");
    }

    public static OctopusChatBungee getInstance() {
        return instance;
    }

    public BungeeNickManager getNickManager() {
        return nickManager;
    }
}
