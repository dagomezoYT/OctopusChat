package org.natth.octopuschat.spigot.managers;

import org.bukkit.configuration.ConfigurationSection;
import org.natth.octopuschat.core.utils.ColorUtils;
import org.natth.octopuschat.spigot.OctopusChatSpigot;

import java.util.HashMap;
import java.util.Map;

public class EmoteManager {

    private final OctopusChatSpigot plugin;
    private final Map<String, String> emotes = new HashMap<>();
    private boolean enabled = false;

    public EmoteManager(OctopusChatSpigot plugin) {
        this.plugin = plugin;
        loadEmotes();
    }

    public void loadEmotes() {
        emotes.clear();
        enabled = plugin.getConfig().getBoolean("emotes.enabled", false);
        if (!enabled) return;

        ConfigurationSection list = plugin.getConfig().getConfigurationSection("emotes.list");
        if (list != null) {
            for (String key : list.getKeys(false)) {
                String value = list.getString(key);
                if (value != null) {
                    emotes.put(key, ColorUtils.color(value));
                }
            }
        }
    }

    public String replaceEmotes(String text) {
        if (!enabled || text == null || text.isEmpty()) return text;
        
        for (Map.Entry<String, String> entry : emotes.entrySet()) {
            if (text.contains(entry.getKey())) {
                text = text.replace(entry.getKey(), entry.getValue());
            }
        }
        return text;
    }
}
