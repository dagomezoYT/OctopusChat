package org.natth.octopuschat.spigot.managers;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NickManager {
    
    // In a real network, this should save to MySQL or Redis.
    // For now we keep it in memory so YouTubers can set it per session.
    private final Map<UUID, String> activeNicks = new HashMap<>();
    private final java.util.Set<UUID> anonymousPlayers = new java.util.HashSet<>();

    private static final String[] RANDOM_NAMES = {
        "Steve", "Alex", "MiningPro", "NetherBoy", "CraftMaster", "DiamondFan", 
        "CreeperHunter", "RedstoneGuy", "SkyBlocker", "EndDragon", "BlockBuilder", 
        "PVPKing", "ZombieSlayer", "BedWarsPro", "IronMan", "GoldDigger"
    };

    public void setNick(Player player, String nick) {
        activeNicks.put(player.getUniqueId(), nick);
        player.setDisplayName(nick);
    }
    
    public String setRandomNick(Player player) {
        String randomNick = RANDOM_NAMES[new java.util.Random().nextInt(RANDOM_NAMES.length)];
        // Add a random number to avoid duplicates
        randomNick += (100 + new java.util.Random().nextInt(899));
        setNick(player, randomNick);
        setAnonymous(player, true);
        return randomNick;
    }

    public void setAnonymous(Player player, boolean anonymous) {
        if (anonymous) {
            anonymousPlayers.add(player.getUniqueId());
        } else {
            anonymousPlayers.remove(player.getUniqueId());
        }
    }

    public boolean isAnonymous(Player player) {
        return anonymousPlayers.contains(player.getUniqueId());
    }
    
    public void removeNick(Player player) {
        activeNicks.remove(player.getUniqueId());
        anonymousPlayers.remove(player.getUniqueId());
        player.setDisplayName(player.getName());
    }
    
    public boolean hasNick(Player player) {
        return activeNicks.containsKey(player.getUniqueId());
    }
    
    public String getNick(Player player) {
        return activeNicks.getOrDefault(player.getUniqueId(), player.getName());
    }
}
