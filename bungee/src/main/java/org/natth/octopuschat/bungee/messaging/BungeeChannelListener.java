package org.natth.octopuschat.bungee.messaging;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import org.natth.octopuschat.bungee.OctopusChatBungee;

import java.util.UUID;

public class BungeeChannelListener implements Listener {

    private final OctopusChatBungee plugin;

    public BungeeChannelListener(OctopusChatBungee plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPluginMessage(PluginMessageEvent event) {
        if (!event.getTag().equals("octopuschat:channel")) {
            return;
        }

        ByteArrayDataInput in = ByteStreams.newDataInput(event.getData());
        String subchannel = in.readUTF();

        if (subchannel.equals("SET_NICK")) {
            String uuidStr = in.readUTF();
            String nick = in.readUTF();
            boolean anonymous = false;
            try {
                // Try reading the anonymous boolean if present
                anonymous = in.readBoolean();
            } catch (Exception ignored) {}
            
            try {
                UUID uuid = UUID.fromString(uuidStr);
                if (nick.equalsIgnoreCase("OFF")) {
                    plugin.getNickManager().removeNick(uuid);
                } else {
                    plugin.getNickManager().setNick(uuid, nick, anonymous);
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Error parsing UUID on SET_NICK: " + uuidStr);
            }
        }
    }
}
