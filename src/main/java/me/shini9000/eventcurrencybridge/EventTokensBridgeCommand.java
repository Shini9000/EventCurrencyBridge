package me.shini9000.eventcurrencybridge;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.List;

public final class EventTokensBridgeCommand implements CommandExecutor, TabCompleter {
    private final EventCurrencyBridge plugin;

    public EventTokensBridgeCommand(EventCurrencyBridge plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("eventcurrency.bridge.use")) {
            sender.sendMessage("You don't have permission.");
            return true;
        }

        if (args.length < 3) {
            sender.sendMessage("Usage: /" + label + " <give|take|set> <player> <amount>");
            return true;
        }

        String action = args[0].toLowerCase();
        String targetName = args[1];
        String amountStr = args[2];

        long amount;
        try {
            amount = Long.parseLong(amountStr);
        } catch (NumberFormatException ex) {
            sender.sendMessage("Amount must be a whole number.");
            return true;
        }

        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            sender.sendMessage("Player not found or not online: " + targetName);
            return true;
        }

        // Carrier must be an online player to send the plugin message.
        Player carrier = (sender instanceof Player p) ? p : target;

        try {
            ByteArrayOutputStream bout = new ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(bout)) {
                // Payload: UTF action, UTF targetUuid, long amount, UTF executorName
                out.writeUTF(action);
                out.writeUTF(target.getUniqueId().toString());
                out.writeLong(amount);
                out.writeUTF(sender.getName());
            }

            carrier.sendPluginMessage(plugin, EventCurrencyBridge.CHANNEL, bout.toByteArray());
            sender.sendMessage("Forwarded: " + action + " " + target.getName() + " " + amount);
        } catch (Exception e) {
            sender.sendMessage("Failed to send command to proxy. See console.");
            plugin.getLogger().warning("Error sending plugin message: " + e.getMessage());
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return filter(List.of("give", "take", "set"), args[0]);
        if (args.length == 2) return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
        if (args.length == 3) return filter(List.of("1", "10", "100", "1000"), args[2]);
        return List.of();
    }

    private static List<String> filter(List<String> options, String prefix) {
        String p = prefix.toLowerCase();
        List<String> out = new ArrayList<>();
        for (String opt : options) if (opt.toLowerCase().startsWith(p)) out.add(opt);
        return out;
    }
}