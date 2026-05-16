package org.natth.octopuschat.spigot;

import org.bukkit.plugin.java.JavaPlugin;
import org.natth.octopuschat.spigot.managers.NickManager;
import org.natth.octopuschat.spigot.nametag.NametagManager;
import org.natth.octopuschat.spigot.tablist.TabManager;

public class OctopusChatSpigot extends JavaPlugin {
    
    private static OctopusChatSpigot instance;
    private NickManager nickManager;
    private NametagManager nametagManager;
    private TabManager tabManager;
    private org.natth.octopuschat.spigot.managers.EmoteManager emoteManager;

    @Override
    public void onEnable() {
        instance = this;

        // Ensure default config exists
        getConfig().options().copyDefaults(true);
        saveDefaultConfig();
        saveConfig();
        
        this.emoteManager = new org.natth.octopuschat.spigot.managers.EmoteManager(this);
        this.nickManager = new NickManager();
        this.nametagManager = new NametagManager(this);
        this.tabManager = new TabManager(this);

        getServer().getPluginManager().registerEvents(new org.natth.octopuschat.spigot.chat.ChatListener(this), this);
        getServer().getPluginManager().registerEvents(new org.natth.octopuschat.spigot.listeners.PlayerListener(this), this);
        getCommand("nick").setExecutor(new org.natth.octopuschat.spigot.commands.NickCommand(this));
        
        // Add octopuschat reload command
        getCommand("octopuschat").setExecutor((sender, command, label, args) -> {
            if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
                if (sender.hasPermission("octopuschat.admin")) {
                    reloadConfig();
                    emoteManager.loadEmotes();
                    sender.sendMessage("§aOctopusChat config reloaded!");
                    return true;
                }
            }
            sender.sendMessage("§cUsage: /octopuschat reload");
            return true;
        });

        getServer().getMessenger().registerOutgoingPluginChannel(this, "octopuschat:channel");
        getServer().getMessenger().registerIncomingPluginChannel(this, "octopuschat:channel", new org.natth.octopuschat.spigot.messaging.SpigotChannelListener(this));

        getLogger().info("OctopusChat (Spigot Module) Enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("OctopusChat (Spigot Module) Disabled!");
    }

    public static OctopusChatSpigot getInstance() {
        return instance;
    }

    public org.natth.octopuschat.spigot.managers.EmoteManager getEmoteManager() { return emoteManager; }
    public NickManager getNickManager() { return nickManager; }
    public NametagManager getNametagManager() { return nametagManager; }
    public TabManager getTabManager() { return tabManager; }
}
