package org.natth.octopuschat.velocity.messaging;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import org.natth.octopuschat.velocity.OctopusChatVelocity;

import java.util.UUID;

public class VelocityChannelListener {

    private final OctopusChatVelocity plugin;

    public VelocityChannelListener(OctopusChatVelocity plugin) {
        this.plugin = plugin;
    }

    @Subscribe
    public void onPluginMessage(PluginMessageEvent event) {
        if (!event.getIdentifier().getId().equals("octopuschat:channel")) {
            return;
        }

        ByteArrayDataInput in = ByteStreams.newDataInput(event.getData());
        String subchannel = in.readUTF();

        if (subchannel.equals("SET_NICK")) {
            String uuidStr = in.readUTF();
            String nick = in.readUTF();
            try {
                UUID uuid = UUID.fromString(uuidStr);
                if (nick.equalsIgnoreCase("OFF")) {
                    plugin.getNickManager().removeNick(uuid);
                } else {
                    plugin.getNickManager().setNick(uuid, nick);
                }
            } catch (Exception e) {
                plugin.getLogger().warn("Error parsing UUID on SET_NICK: " + uuidStr);
            }
        }
    }
}
