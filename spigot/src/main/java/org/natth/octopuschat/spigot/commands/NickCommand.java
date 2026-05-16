package org.natth.octopuschat.spigot.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.natth.octopuschat.core.utils.ColorUtils;
import org.natth.octopuschat.spigot.OctopusChatSpigot;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class NickCommand implements CommandExecutor {

    private final OctopusChatSpigot plugin;

    public NickCommand(OctopusChatSpigot plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cThis command is for players only.");
            return true;
        }

        Player player = (Player) sender;
        if (!player.hasPermission("octopuschat.nick")) {
            player.sendMessage("§cYou don't have permission to use this command.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage("§cUso: /nick <nombre> §7o §c/nick off");
            return true;
        }

        String targetNick = args[0];

        if (targetNick.equalsIgnoreCase("off")) {
            plugin.getNickManager().removeNick(player);
            plugin.getNametagManager().applyNametag(player);
            plugin.getTabManager().updateTablist(player);
            sendNickSync(player, "OFF", false);
            player.sendMessage("§aTu apodo ha sido removido. Ahora eres §f" + player.getName() + "§a.");
            return true;
        }

        if (targetNick.equalsIgnoreCase("random")) {
            String newNick = plugin.getNickManager().setRandomNick(player);
            plugin.getNametagManager().applyNametag(player);
            plugin.getTabManager().updateTablist(player);
            sendNickSync(player, newNick, true);
            player.sendMessage("§aTu identidad secreta ahora es §f" + newNick + "§a.");
            player.sendMessage("§7Tu rango real ha sido ocultado para otros jugadores.");
            return true;
        }

        if (targetNick.length() > 16) {
            player.sendMessage("§cEl apodo no puede exceder los 16 caracteres de largo.");
            return true;
        }

        plugin.getNickManager().setNick(player, targetNick);
        plugin.getNickManager().setAnonymous(player, false); // Manual nick doesn't hide rank by default
        plugin.getNametagManager().applyNametag(player);
        plugin.getTabManager().updateTablist(player);
        sendNickSync(player, targetNick, false);
        player.sendMessage("§aTu apodo ahora es §f" + targetNick + "§a.");
        return true;
    }

    private void sendNickSync(Player player, String nick, boolean anonymous) {
        try {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(b);
            out.writeUTF("SET_NICK");
            out.writeUTF(player.getUniqueId().toString());
            out.writeUTF(nick);
            out.writeBoolean(anonymous);
            player.sendPluginMessage(plugin, "octopuschat:channel", b.toByteArray());
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to dispatch SET_NICK to proxy.");
        }
    }
}
