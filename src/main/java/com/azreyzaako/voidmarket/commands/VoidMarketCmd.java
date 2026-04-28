package com.azreyzaako.voidmarket.commands;

import com.azreyzaako.voidmarket.VoidMarket;
import com.azreyzaako.voidmarket.gui.MarketGui;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class VoidMarketCmd implements CommandExecutor {

    private final VoidMarket plugin;

    public VoidMarketCmd(VoidMarket plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("voidmarket.use")) {
            plugin.adventure().player(player).sendMessage(MiniMessage.miniMessage().deserialize(
                    plugin.getConfig().getString("messages.prefix") + plugin.getConfig().getString("messages.no-permission")
            ));
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("reload") && player.hasPermission("voidmarket.admin")) {
            plugin.reloadConfig();
            plugin.getMarketManager().loadItems();
            player.sendMessage("§aVoidMarket configuration reloaded!");
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("update") && player.hasPermission("voidmarket.admin")) {
            plugin.getMarketManager().updatePrices();
            plugin.adventure().all().sendMessage(MiniMessage.miniMessage().deserialize(
                    plugin.getConfig().getString("messages.prefix") + plugin.getConfig().getString("messages.price-update")
            ));
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("spawnnpc") && player.hasPermission("voidmarket.admin")) {
            plugin.getNpcManager().spawnMerchant(player.getLocation());
            player.sendMessage("§d[VoidMarket] §fVoid Merchant spawned at your location!");
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("removenpcs") && player.hasPermission("voidmarket.admin")) {
            plugin.getNpcManager().removeAll();
            player.sendMessage("§d[VoidMarket] §fAll Void Merchants removed!");
            return true;
        }

        // Open GUI
        new MarketGui(plugin, player).open();
        return true;
    }
}
