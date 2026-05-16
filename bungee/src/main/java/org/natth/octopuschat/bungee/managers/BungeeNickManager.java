package org.natth.octopuschat.bungee.managers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BungeeNickManager {
    
    // In a real network, use Redis. For a simple proxy, memory works if it's a single Bungee instance.
    private final Map<UUID, String> globalNicks = new HashMap<>();
    private final java.util.Set<UUID> anonymousPlayers = new java.util.HashSet<>();

    public void setNick(UUID uuid, String nick, boolean anonymous) {
        globalNicks.put(uuid, nick);
        if (anonymous) {
            anonymousPlayers.add(uuid);
        } else {
            anonymousPlayers.remove(uuid);
        }
    }
    
    public void removeNick(UUID uuid) {
        globalNicks.remove(uuid);
        anonymousPlayers.remove(uuid);
    }
    
    public boolean isAnonymous(UUID uuid) {
        return anonymousPlayers.contains(uuid);
    }

    public boolean hasNick(UUID uuid) {
        return globalNicks.containsKey(uuid);
    }
    
    public String getNick(UUID uuid) {
        return globalNicks.get(uuid); // Returns null if no nick
    }
}
