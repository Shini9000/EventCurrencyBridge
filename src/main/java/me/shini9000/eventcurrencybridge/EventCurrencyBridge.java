package me.shini9000.eventcurrencybridge;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class EventCurrencyBridge extends JavaPlugin {
    public static final String CHANNEL = "eventcurrency:cmd";

    @Override
    public void onEnable() {
        // Register outgoing plugin messaging channel to Velocity
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, CHANNEL);

        // Register command + tab completer
        var exec = new EventTokensBridgeCommand(this);
        if (getCommand("eventtokens") != null) {
            getCommand("eventtokens").setExecutor(exec);
            getCommand("eventtokens").setTabCompleter(exec);
        }

        getLogger().info("EventCurrencyBridge enabled");
    }

    @Override
    public void onDisable() {
        getLogger().info("EventCurrencyBridge disabled");
    }
}