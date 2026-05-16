package org.natth.octopuschat.spigot.tablist;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.natth.octopuschat.core.utils.ColorUtils;
import org.natth.octopuschat.spigot.OctopusChatSpigot;

import java.util.List;

public class TabManager {

    private final OctopusChatSpigot plugin;

    public TabManager(OctopusChatSpigot plugin) {
        this.plugin = plugin;
    }

    public void updateTablist(Player player) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            
            List<String> headerLines = plugin.getConfig().getStringList("tablist.header");
            List<String> footerLines = plugin.getConfig().getStringList("tablist.footer");

            StringBuilder headerBuilder = new StringBuilder();
            for (int i = 0; i < headerLines.size(); i++) {
                headerBuilder.append(ColorUtils.color(parsePlaceholders(player, headerLines.get(i))));
                if (i < headerLines.size() - 1) headerBuilder.append("\n");
            }

            StringBuilder footerBuilder = new StringBuilder();
            for (int i = 0; i < footerLines.size(); i++) {
                footerBuilder.append(ColorUtils.color(parsePlaceholders(player, footerLines.get(i))));
                if (i < footerLines.size() - 1) footerBuilder.append("\n");
            }

            Bukkit.getScheduler().runTask(plugin, () -> {
                try {
                    // Modern 1.13+ API approach using Reflection to avoid compile error on 1.8 API
                    player.getClass().getMethod("setPlayerListHeaderFooter", String.class, String.class)
                            .invoke(player, headerBuilder.toString(), footerBuilder.toString());
                } catch (Exception e) {
                    // Legacy 1.8 - 1.12.2 Reflection Approach
                    try {
                        Object header = getNMSClass("IChatBaseComponent").getDeclaredClasses()[0]
                                .getMethod("a", String.class).invoke(null, "{\"text\":\"" + headerBuilder.toString() + "\"}");
                        Object footer = getNMSClass("IChatBaseComponent").getDeclaredClasses()[0]
                                .getMethod("a", String.class).invoke(null, "{\"text\":\"" + footerBuilder.toString() + "\"}");

                        Object packet = getNMSClass("PacketPlayOutPlayerListHeaderFooter").getConstructor().newInstance();
                        java.lang.reflect.Field headerField = packet.getClass().getDeclaredField("a");
                        headerField.setAccessible(true);
                        headerField.set(packet, header);
                        java.lang.reflect.Field footerField = packet.getClass().getDeclaredField("b");
                        footerField.setAccessible(true);
                        footerField.set(packet, footer);

                        sendPacket(player, packet);
                    } catch (Exception ex) {
                        plugin.getLogger().warning("Failed to send Tablist via Reflection: " + ex.getMessage());
                    }
                }
            });
        });
    }

    private Class<?> getNMSClass(String name) {
        String version = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];
        try {
            return Class.forName("net.minecraft.server." + version + "." + name);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void sendPacket(Player player, Object packet) {
        try {
            Object handle = player.getClass().getMethod("getHandle").invoke(player);
            Object playerConnection = handle.getClass().getField("playerConnection").get(handle);
            playerConnection.getClass().getMethod("sendPacket", getNMSClass("Packet")).invoke(playerConnection, packet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String parsePlaceholders(Player player, String text) {
        String parsed = text.replace("%player%", player.getName());
        
        try {
            if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
                return me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, parsed);
            }
        } catch (NoClassDefFoundError ignored) {}
        
        return parsed;
    }
}
