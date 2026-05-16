package org.natth.octopuschat.spigot.nametag;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.configuration.ConfigurationSection;
import org.natth.octopuschat.core.utils.ColorUtils;
import org.natth.octopuschat.spigot.OctopusChatSpigot;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import java.lang.reflect.Method;

public class NametagManager {

    private final OctopusChatSpigot plugin;
    public NametagManager(OctopusChatSpigot plugin) {
        this.plugin = plugin;
        
        // Periodic task to re-ensure nametags exist in the player's CURRENT scoreboard.
        // This is necessary because other plugins (like OctopusLobby) might swap scoreboards.
        // Running every 0.5 seconds (10 ticks) for better responsiveness.
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                applyNametag(player);
                updateHealthDisplay(player);
            }
        }, 10L, 10L);
    }

    public void applyNametag(Player player) {
        // Now updates this player's nametag for EVERYONE else.
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            updateNametagFor(player, viewer);
        }
    }

    private void updateHealthDisplay(Player target) {
        org.bukkit.plugin.Plugin lobbyPlugin = Bukkit.getPluginManager().getPlugin("OctopusLobby");
        if (lobbyPlugin == null || !lobbyPlugin.isEnabled()) return;

        try {
            // Use reflection to avoid hard dependency on OctopusLobby classes
            Object lobby = lobbyPlugin;
            Method getPreferencesManager = lobby.getClass().getMethod("getPreferencesManager");
            Object prefManager = getPreferencesManager.invoke(lobby);
            Method getPreferences = prefManager.getClass().getMethod("getPreferences", Player.class);

            for (Player viewer : Bukkit.getOnlinePlayers()) {
                Object prefs = getPreferences.invoke(prefManager, viewer);
                boolean showHealth = true; // Default to true
                
                if (prefs != null) {
                    Method isVidaJugadores = prefs.getClass().getMethod("isVidaJugadores");
                    showHealth = (boolean) isVidaJugadores.invoke(prefs);
                }

                Scoreboard sb = viewer.getScoreboard();
                if (sb == null) sb = Bukkit.getScoreboardManager().getMainScoreboard();

                Objective healthObj = sb.getObjective("health_below");
                if (showHealth) {
                    if (healthObj == null) {
                        // Use "dummy" instead of "health" for more reliable manual control and to fix the "0" issue.
                        healthObj = sb.registerNewObjective("health_below", "dummy");
                        healthObj.setDisplayName(ColorUtils.color("&c❤"));
                        healthObj.setDisplaySlot(DisplaySlot.BELOW_NAME);
                    }
                    
                    // Double check display slot in case other plugins changed it.
                    if (healthObj.getDisplaySlot() != DisplaySlot.BELOW_NAME) {
                        healthObj.setDisplaySlot(DisplaySlot.BELOW_NAME);
                    }

                    // Manually set health score to ensure it's not 0.
                    int health = (int) Math.ceil(target.getHealth());
                    healthObj.getScore(target.getName()).setScore(health);
                } else if (healthObj != null) {
                    // Only unregister if it's the specific health objective we created.
                    if (healthObj.getName().equals("health_below")) {
                        healthObj.unregister();
                    }
                }
            }
        } catch (Exception ignored) {
            // Integration failed silently to preserve stability
        }
    }

    private void updateNametagFor(Player target, Player viewer) {
        try {
            LuckPerms lp = LuckPermsProvider.get();
            User user = lp.getUserManager().getUser(target.getUniqueId());
            if (user == null) return;

            boolean isAnonymous = plugin.getNickManager().isAnonymous(target);
            String groupName = isAnonymous ? "default" : user.getPrimaryGroup();
            
            Group group = lp.getGroupManager().getGroup(groupName);
            int weight = group != null && group.getWeight().isPresent() ? group.getWeight().getAsInt() : 0;
            
            String sortId = String.format("%03d", Math.max(0, 999 - weight));
            String teamName = sortId + "_" + (isAnonymous ? target.getUniqueId().toString().substring(0, 10) : target.getName());
            
            if (teamName.length() > 16) {
                teamName = teamName.substring(0, 16);
            }

            Scoreboard sb = viewer.getScoreboard();
            if (sb == null) {
                sb = Bukkit.getScoreboardManager().getMainScoreboard();
            }

            Team team = sb.getTeam(teamName);
            if (team == null) {
                for (Team oldTeam : sb.getTeams()) {
                    if (oldTeam.hasEntry(target.getName())) {
                        oldTeam.removeEntry(target.getName());
                    }
                }
                team = sb.registerNewTeam(teamName);
            }

            String prefix = user.getCachedData().getMetaData().getPrefix() == null ? "" : user.getCachedData().getMetaData().getPrefix();
            String suffix = user.getCachedData().getMetaData().getSuffix() == null ? "" : user.getCachedData().getMetaData().getSuffix();
            
            if (isAnonymous) {
                // Anonymous mode: use a fixed prefix instead of the real one
                prefix = "&7Usuario ";
                suffix = "";
            }

            ConfigurationSection groupSection = plugin.getConfig().getConfigurationSection("group-formats." + groupName.toLowerCase());
            String nametagPrefixFormat = (groupSection != null && groupSection.contains("nametag")) ? groupSection.getString("nametag") : "{prefix}";
            
            String resolvedPrefix = nametagPrefixFormat.replace("{prefix}", prefix);
            resolvedPrefix = plugin.getEmoteManager().replaceEmotes(resolvedPrefix);
            if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
                resolvedPrefix = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(target, resolvedPrefix);
            }
            
            resolvedPrefix = resolvedPrefix.trim();
            if (!resolvedPrefix.isEmpty() && !resolvedPrefix.endsWith(" ")) {
                resolvedPrefix += " ";
            }
            
            // Sync player name color and style with the last color/formatting of the prefix
            String lastFormatting = ColorUtils.getLastColor(resolvedPrefix);
            // If lastFormatting is empty but we have a nick, it might need default coloring
            // But usually prefix always has something or we default to &f
            String coloredPrefix = ColorUtils.color(resolvedPrefix + lastFormatting);
            
            if (!isModern() && coloredPrefix.length() > 16) {
                coloredPrefix = coloredPrefix.substring(0, 16);
            }
            team.setPrefix(coloredPrefix);

            String coloredSuffix = ColorUtils.color(plugin.getEmoteManager().replaceEmotes(suffix));
            if (!isModern() && coloredSuffix.length() > 16) {
                coloredSuffix = coloredSuffix.substring(0, 16);
            }
            team.setSuffix(coloredSuffix);

            if (!team.hasEntry(target.getName())) {
                team.addEntry(target.getName());
            }

            if (target.equals(viewer)) {
                updateTabName(target, user, groupSection, prefix, suffix, isAnonymous);
            }
            
        } catch (Exception ignored) {}
    }

    private void updateTabName(Player player, User user, ConfigurationSection groupSection, String prefix, String suffix, boolean isAnonymous) {
        String tabFormat = plugin.getConfig().getString("nametag.format", "{prefix}{player}{suffix}");
        if (groupSection != null && groupSection.contains("tablist")) {
            tabFormat = groupSection.getString("tablist");
        }
        
        String safePrefix = prefix.trim();
        if (!safePrefix.isEmpty() && !safePrefix.endsWith(" ")) {
            safePrefix += " ";
        }
        
        String tabName = tabFormat.replace("{prefix}", safePrefix)
                                  .replace("{player}", plugin.getNickManager().getNick(player))
                                  .replace("{suffix}", suffix);
                                  
        tabName = plugin.getEmoteManager().replaceEmotes(tabName);
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            tabName = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, tabName);
        }
        String displayName = ColorUtils.color(tabName);
        
        if (!isModern() && displayName.length() > 16) {
           displayName = displayName.substring(0, 16);
        }
        player.setPlayerListName(displayName);
    }
    
    public void cleanup(Player player) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            Scoreboard sb = viewer.getScoreboard();
            if (sb == null) continue;
            for (Team team : sb.getTeams()) {
                if (team.hasEntry(player.getName())) {
                    team.removeEntry(player.getName());
                    if (team.getName().contains(player.getName())) {
                        team.unregister();
                    }
                }
            }
        }
    }

    private boolean isModern() {
        return Bukkit.getVersion().contains("1.13") || 
               Bukkit.getVersion().contains("1.14") || 
               Bukkit.getVersion().contains("1.15") || 
               Bukkit.getVersion().contains("1.16") || 
               Bukkit.getVersion().contains("1.17") || 
               Bukkit.getVersion().contains("1.18") || 
               Bukkit.getVersion().contains("1.19") || 
               Bukkit.getVersion().contains("1.20") || 
               Bukkit.getVersion().contains("1.21");
    }
}
