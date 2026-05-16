package org.natth.octopuschat.spigot.messaging;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.natth.octopuschat.spigot.OctopusChatSpigot;

import java.util.UUID;

public class SpigotChannelListener implements PluginMessageListener {

    private final OctopusChatSpigot plugin;

    public SpigotChannelListener(OctopusChatSpigot plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!channel.equals("octopuschat:channel")) {
            return;
        }

        ByteArrayDataInput in = ByteStreams.newDataInput(message);
        String subchannel = in.readUTF();

        if (subchannel.equals("NICK_SYNC")) {
            String uuidStr = in.readUTF();
            String nick = in.readUTF();
            boolean anonymous = false;
            try {
                anonymous = in.readBoolean();
            } catch (Exception ignored) {}

            try {
                UUID uuid = UUID.fromString(uuidStr);
                Player target = Bukkit.getPlayer(uuid);
                
                if (target != null && target.isOnline()) {
                    if (nick.equalsIgnoreCase("OFF")) {
                        plugin.getNickManager().removeNick(target);
                    } else {
                        plugin.getNickManager().setNick(target, nick);
                        plugin.getNickManager().setAnonymous(target, anonymous);
                    }
                    plugin.getNametagManager().applyNametag(target);
                    plugin.getTabManager().updateTablist(target);
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Error parsing UUID on NICK_SYNC: " + uuidStr);
            }
        }
    }
}
