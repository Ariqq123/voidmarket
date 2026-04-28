package com.azreyzaako.voidmarket.gui;

import com.azreyzaako.voidmarket.VoidMarket;
import com.azreyzaako.voidmarket.manager.MarketManager;
import com.cryptomorin.xseries.XMaterial;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MarketGui implements Listener {

    private final VoidMarket plugin;
    private final Player player;
    private static final Map<UUID, Object> transactionLocks = new ConcurrentHashMap<>();

    public MarketGui(VoidMarket plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    public void open() {
        Inventory inv = Bukkit.createInventory(null, 54, "§8Void Market");

        // Advanced Layout: Frame
        ItemStack border = XMaterial.PURPLE_STAINED_GLASS_PANE.parseItem();
        ItemMeta borderMeta = border.getItemMeta();
        borderMeta.setDisplayName(" ");
        border.setItemMeta(borderMeta);

        ItemStack filler = XMaterial.BLACK_STAINED_GLASS_PANE.parseItem();
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);

        for (int i = 0; i < 54; i++) {
            if (i < 9 || i >= 45 || i % 9 == 0 || (i + 1) % 9 == 0) {
                inv.setItem(i, border);
            } else {
                inv.setItem(i, filler);
            }
        }

        // Add Market Items
        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
        int index = 0;
        for (MarketManager.MarketItem item : plugin.getMarketManager().getMarketItems().values()) {
            if (index >= slots.length) break;
            inv.setItem(slots[index], createMarketIcon(item));
            index++;
        }

        // Stats / Clock Item
        inv.setItem(49, createClockIcon());

        player.openInventory(inv);
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    private ItemStack createClockIcon() {
        ItemStack clock = XMaterial.CLOCK.parseItem();
        ItemMeta meta = clock.getItemMeta();
        meta.setDisplayName("§d§lNext Price Shift");

        long timeLeft = (plugin.getNextUpdateTime() - System.currentTimeMillis()) / 1000;
        long minutes = timeLeft / 60;
        long seconds = timeLeft % 60;

        List<String> lore = new ArrayList<>();
        lore.add("§7Prices will fluctuate in:");
        lore.add("§f" + minutes + "m " + seconds + "s");
        lore.add("");
        lore.add("§8§oMarket updates automatically.");
        meta.setLore(lore);
        clock.setItemMeta(meta);
        return clock;
    }

    private ItemStack createMarketIcon(MarketManager.MarketItem item) {
        ItemStack stack = new ItemStack(item.getMaterial());
        ItemMeta meta = stack.getItemMeta();

        String trendIcon = "";
        String trendColor = "<gray>";
        double change = item.getCurrentPrice() - item.getLastPrice();
        
        if (item.getTrend() == MarketManager.PriceTrend.UP) {
            trendIcon = "▲";
            trendColor = "<green>";
        } else if (item.getTrend() == MarketManager.PriceTrend.DOWN) {
            trendIcon = "▼";
            trendColor = "<red>";
        } else {
            trendIcon = "■";
            trendColor = "<yellow>";
        }

        String volColor = "<green>";
        if (item.getVolatility() > 0.08) volColor = "<yellow>";
        if (item.getVolatility() > 0.12) volColor = "<red>";

        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add("<gray>Current Price: <white>$" + String.format("%.2f", item.getCurrentPrice()));
        lore.add("<gray>Trend: " + trendColor + trendIcon + " (" + (change >= 0 ? "+" : "") + String.format("%.2f", change) + ")</gray>");
        lore.add("<gray>History: <purple>" + getSparkline(item.getHistory()) + "</purple></gray>");
        lore.add("");
        lore.add("<yellow>Left-Click to BUY (1x)</yellow>");
        lore.add("<gold>Right-Click to SELL (1x)</gold>");
        lore.add("<aqua>Shift-Click to BUY/SELL ALL (64x)</aqua>");
        lore.add("");
        lore.add("<dark_gray>Volatility: " + volColor + (int)(item.getVolatility() * 100) + "%</dark_gray>");

        meta.setDisplayName(LegacyComponentSerializer.legacySection().serialize(
                MiniMessage.miniMessage().deserialize("<purple><bold>" + item.getMaterial().name().replace("_", " ") + "</bold></purple>")
        ));

        List<String> legacyLore = new ArrayList<>();
        for (String line : lore) {
            legacyLore.add(LegacyComponentSerializer.legacySection().serialize(MiniMessage.miniMessage().deserialize(line)));
        }
        meta.setLore(legacyLore);

        stack.setItemMeta(meta);
        return stack;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTitle().equals("§8Void Market")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals("§8Void Market")) return;
        event.setCancelled(true);

        if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) return;
        
        Material material = event.getCurrentItem().getType();
        MarketManager.MarketItem marketItem = plugin.getMarketManager().getMarketItems().get(material);
        
        if (marketItem == null) {
            if (material == Material.CLOCK) {
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
            }
            return;
        }

        Player clicker = (Player) event.getWhoClicked();
        
        // Economy Race Protection: Per-player synchronization
        synchronized (transactionLocks.computeIfAbsent(clicker.getUniqueId(), k -> new Object())) {
            double price = marketItem.getCurrentPrice();
            int amount = event.isShiftClick() ? 64 : 1;
            double totalPrice = price * amount;

            if (event.isLeftClick()) {
                // BUY
                if (plugin.getEconomy().getBalance(clicker) < totalPrice) {
                    sendMsg(clicker, "<red>Insufficient funds! You need <white>$" + String.format("%.2f", totalPrice) + "</white></red>");
                    clicker.playSound(clicker.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
                    return;
                }

                plugin.getEconomy().withdrawPlayer(clicker, totalPrice);
                ItemStack toAdd = new ItemStack(material, amount);
                clicker.getInventory().addItem(toAdd);
                
                sendMsg(clicker, "<gray>Bought <purple>" + amount + "x " + material.name() + "</purple> for <green>$" + String.format("%.2f", totalPrice) + "</green>");
                clicker.playSound(clicker.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.2f);
                
            } else if (event.isRightClick()) {
                // SELL
                if (!clicker.getInventory().containsAtLeast(new ItemStack(material), amount)) {
                    sendMsg(clicker, "<red>You don't have enough <white>" + material.name() + "</white> to sell!</red>");
                    clicker.playSound(clicker.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
                    return;
                }

                plugin.getEconomy().depositPlayer(clicker, totalPrice);
                clicker.getInventory().removeItem(new ItemStack(material, amount));

                sendMsg(clicker, "<gray>Sold <purple>" + amount + "x " + material.name() + "</purple> for <green>$" + String.format("%.2f", totalPrice) + "</green>");
                clicker.playSound(clicker.getLocation(), Sound.ENTITY_VILLAGER_YES, 0.8f, 1.0f);
            }
        }
    }

    private void sendMsg(Player p, String msg) {
        plugin.adventure().player(p).sendMessage(MiniMessage.miniMessage().deserialize(
                plugin.getConfig().getString("messages.prefix") + msg
        ));
    }

    private String getSparkline(List<Double> history) {
        if (history.size() < 2) return "---";
        
        char[] blocks = {' ', '▂', '▃', '▄', '▅', '▆', '▇', '█'};
        double min = history.stream().min(Double::compare).orElse(0.0);
        double max = history.stream().max(Double::compare).orElse(1.0);
        double range = max - min;

        StringBuilder sb = new StringBuilder();
        for (double val : history) {
            int index = (range == 0) ? 4 : (int) (((val - min) / range) * (blocks.length - 1));
            sb.append(blocks[index]);
        }
        return sb.toString();
    }
}
