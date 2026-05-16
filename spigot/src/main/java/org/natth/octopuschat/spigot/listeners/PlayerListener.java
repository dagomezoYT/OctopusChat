package org.natth.octopuschat.spigot.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.natth.octopuschat.spigot.OctopusChatSpigot;

public class PlayerListener implements Listener {

    private final OctopusChatSpigot plugin;

    public PlayerListener(OctopusChatSpigot plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        
        // Let other plugins process join first
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            plugin.getNametagManager().applyNametag(player);
            plugin.getTabManager().updateTablist(player);
        }, 5L);
    }
    
    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            plugin.getNametagManager().applyNametag(player);
            plugin.getTabManager().updateTablist(player);
        }, 5L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getNametagManager().cleanup(event.getPlayer());
        plugin.getNickManager().removeNick(event.getPlayer());
    }
}
