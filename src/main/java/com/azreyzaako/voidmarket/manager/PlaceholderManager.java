package com.azreyzaako.voidmarket.manager;

import com.azreyzaako.voidmarket.VoidMarket;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class PlaceholderManager extends PlaceholderExpansion {

    private final VoidMarket plugin;

    public PlaceholderManager(VoidMarket plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "voidmarket";
    }

    @Override
    public @NotNull String getAuthor() {
        return plugin.getDescription().getAuthors().toString();
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String identifier) {
        // format: price_DIAMOND, trend_DIAMOND, change_DIAMOND
        String[] parts = identifier.split("_", 2);
        if (parts.length < 2) return null;

        String type = parts[0];
        String matName = parts[1].toUpperCase();

        Material material;
        try {
            material = Material.valueOf(matName);
        } catch (IllegalArgumentException e) {
            return "Invalid Material";
        }

        MarketManager.MarketItem item = plugin.getMarketManager().getMarketItems().get(material);
        if (item == null) return "Not in Market";

        switch (type.toLowerCase()) {
            case "price":
                return String.format("%.2f", item.getCurrentPrice());
            case "trend":
                if (item.getTrend() == MarketManager.PriceTrend.UP) return "▲";
                if (item.getTrend() == MarketManager.PriceTrend.DOWN) return "▼";
                return "■";
            case "change":
                double diff = item.getCurrentPrice() - item.getLastPrice();
                return (diff >= 0 ? "+" : "") + String.format("%.2f", diff);
            default:
                return null;
        }
    }
}
