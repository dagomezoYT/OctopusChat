package org.natth.octopuschat.bungee.listeners;

import net.md_5.bungee.api.event.ServerConnectedEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import org.natth.octopuschat.bungee.OctopusChatBungee;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

public class BungeePlayerListener implements Listener {

    private final OctopusChatBungee plugin;

    public BungeePlayerListener(OctopusChatBungee plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onServerConnect(ServerConnectedEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        String nick = plugin.getNickManager().getNick(uuid);
        if (nick != null) {
            boolean anonymous = plugin.getNickManager().isAnonymous(uuid);
            plugin.getProxy().getScheduler().runAsync(plugin, () -> {
                sendNickUpdateToSpigot(event.getServer().getInfo(), uuid.toString(), nick, anonymous);
            });
        }
    }

    private void sendNickUpdateToSpigot(net.md_5.bungee.api.config.ServerInfo server, String uuid, String nick, boolean anonymous) {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(b);
        try {
            out.writeUTF("NICK_SYNC");
            out.writeUTF(uuid);
            out.writeUTF(nick);
            out.writeBoolean(anonymous);
            server.sendData("octopuschat:channel", b.toByteArray());
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to sync nick for " + uuid + " to " + server.getName());
        }
    }
}
