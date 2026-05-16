package org.natth.octopuschat.velocity.managers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class VelocityNickManager {
    
    private final Map<UUID, String> globalNicks = new HashMap<>();

    public void setNick(UUID uuid, String nick) {
        globalNicks.put(uuid, nick);
    }
    
    public void removeNick(UUID uuid) {
        globalNicks.remove(uuid);
    }
    
    public boolean hasNick(UUID uuid) {
        return globalNicks.containsKey(uuid);
    }
    
    public String getNick(UUID uuid) {
        return globalNicks.get(uuid); 
    }
}
