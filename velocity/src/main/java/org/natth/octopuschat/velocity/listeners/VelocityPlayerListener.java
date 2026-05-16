package org.natth.octopuschat.velocity.listeners;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.ServerConnectedEvent;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import org.natth.octopuschat.velocity.OctopusChatVelocity;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class VelocityPlayerListener {

    private final OctopusChatVelocity plugin;

    public VelocityPlayerListener(OctopusChatVelocity plugin) {
        this.plugin = plugin;
    }

    @Subscribe
    public void onServerConnect(ServerConnectedEvent event) {
        String nick = plugin.getNickManager().getNick(event.getPlayer().getUniqueId());
        if (nick != null) {
            RegisteredServer server = event.getServer();
            // Send nick data to newly connected spigot server
            sendNickUpdateToSpigot(server, event.getPlayer().getUniqueId().toString(), nick);
        }
    }

    private void sendNickUpdateToSpigot(RegisteredServer server, String uuid, String nick) {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(b);
        try {
            out.writeUTF("NICK_SYNC");
            out.writeUTF(uuid);
            out.writeUTF(nick);
            server.sendPluginMessage(MinecraftChannelIdentifier.from("octopuschat:channel"), b.toByteArray());
        } catch (IOException e) {
            plugin.getLogger().warn("Failed to sync nick for " + uuid + " to " + server.getServerInfo().getName());
        }
    }
}
