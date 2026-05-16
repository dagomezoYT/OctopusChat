package org.natth.octopuschat.spigot.chat;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.cacheddata.CachedMetaData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.configuration.ConfigurationSection;
import org.natth.octopuschat.core.utils.ColorUtils;
import org.natth.octopuschat.spigot.OctopusChatSpigot;
import org.bukkit.plugin.Plugin;

import java.util.UUID;

public class ChatListener implements Listener {

    private final OctopusChatSpigot plugin;

    public ChatListener(OctopusChatSpigot plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String message = event.getMessage();

        // Check if player has permission to use colors
        if (player.hasPermission("octopuschat.color")) {
            message = ColorUtils.color(message);
        }

        // Check if player is nicknamed
        String name = plugin.getNickManager().getNick(player);

        // Get LuckPerms prefix and suffix
        try {
            LuckPerms api = LuckPermsProvider.get();
            User user = api.getUserManager().getUser(player.getUniqueId());
            if (user != null) {
                CachedMetaData metaData = user.getCachedData().getMetaData();
                String prefix = metaData.getPrefix() == null ? "" : metaData.getPrefix();
                String suffix = metaData.getSuffix() == null ? "" : metaData.getSuffix();
                String primaryGroup = user.getPrimaryGroup();
                
                // Process Emotes
                prefix = plugin.getEmoteManager().replaceEmotes(prefix);
                suffix = plugin.getEmoteManager().replaceEmotes(suffix);
                
                // Robust Spacing Fix: Trim trailing whitespace and then add exactly one space if not empty.
                // This overcomes color codes that might be at the end of the prefix.
                prefix = prefix.trim();
                if (!prefix.isEmpty() && !prefix.endsWith(" ")) {
                    prefix += " ";
                }
                
                // Fetch config format
                String formatStr = plugin.getConfig().getString("chat.format", "{prefix}{player}{suffix} &8: &f{message}");
                
                // Check for Group Specific Format
                ConfigurationSection groupSection = plugin.getConfig().getConfigurationSection("group-formats." + primaryGroup.toLowerCase());
                if (groupSection != null && groupSection.contains("chat")) {
                    formatStr = groupSection.getString("chat");
                }
                
                // Process placeholders
                String parsedInfo = formatStr.replace("{prefix}", prefix)
                                             .replace("{player}", name)
                                             .replace("{suffix}", suffix);
                                             
                if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
                    parsedInfo = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, parsedInfo);
                }
                
                // Colorize the base format
                parsedInfo = ColorUtils.color(parsedInfo);
                
                // Inject message to avoid color/placeholder injection vulnerabilities from the player's message
                String format = parsedInfo.replace("{message}", message);
                
                // Override default Bukkit formatting.
                event.setCancelled(true);
                
                // OctopusLobby and Partys Integrations
                Plugin lobbyPlugin = Bukkit.getPluginManager().getPlugin("OctopusLobby");
                Plugin partysPlugin = Bukkit.getPluginManager().getPlugin("OctopusPartys");
                Object partysApi = null;
                
                if (partysPlugin != null && partysPlugin.isEnabled()) {
                    try {
                        partysApi = partysPlugin.getClass().getMethod("getApi").invoke(partysPlugin);
                    } catch (Exception ignored) {}
                }

                // Send to each recipient if they allow it
                for (Player recipient : event.getRecipients()) {
                    boolean send = true;
                    
                    // Emulate cross-plugin check safely via Reflection or Instance check
                    if (lobbyPlugin != null && lobbyPlugin.isEnabled()) {
                        try {
                            Object prefsManager = lobbyPlugin.getClass().getMethod("getPreferencesManager").invoke(lobbyPlugin);
                            Object prefs = prefsManager.getClass().getMethod("getPreferences", Player.class).invoke(prefsManager, recipient);
                            
                            if (prefs != null) {
                                String privacidad = (String) prefs.getClass().getMethod("getPrivacidadMensajes").invoke(prefs);
                                
                                if ("NADIE".equals(privacidad)) {
                                    send = false;
                                } else if ("AMIGOS".equals(privacidad) && !player.equals(recipient)) {
                                    boolean areFriends = false;
                                    if (partysApi != null) {
                                        areFriends = (boolean) partysApi.getClass()
                                                .getMethod("areFriends", UUID.class, UUID.class)
                                                .invoke(partysApi, player.getUniqueId(), recipient.getUniqueId());
                                    }
                                    if (!areFriends) {
                                        send = false;
                                    }
                                }
                            }
                        } catch (Exception ignored) {}
                    }

                    if (send || recipient.hasPermission("octopuslobby.bypass.mod")) {
                        recipient.sendMessage(format);
                    }
                }
                plugin.getServer().getConsoleSender().sendMessage(format);
                
            }
        } catch (NoClassDefFoundError | IllegalStateException e) {
            // LuckPerms not found or api not initialized. Fallback:
            event.setFormat(name + " §7: §f" + message);
        }
    }
}
