package com.azreyzaako.voidmarket.manager;

import com.azreyzaako.voidmarket.VoidMarket;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class MarketManager {

    private final VoidMarket plugin;
    private final Map<Material, MarketItem> marketItems = new HashMap<>();
    private final Random random = new Random();

    public MarketManager(VoidMarket plugin) {
        this.plugin = plugin;
    }

    public void loadItems() {
        marketItems.clear();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("items");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            try {
                Material material = Material.valueOf(key);
                double basePrice = section.getDouble(key + ".base-price");
                double minPrice = section.getDouble(key + ".min-price");
                double maxPrice = section.getDouble(key + ".max-price");
                double volatility = section.getDouble(key + ".volatility");

                marketItems.put(material, new MarketItem(material, basePrice, minPrice, maxPrice, volatility));
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid material in config: " + key);
            }
        }
        loadCurrentPrices();
    }

    public void saveCurrentPrices() {
        File dataFile = new File(plugin.getDataFolder(), "data.yml");
        FileConfiguration data = YamlConfiguration.loadConfiguration(dataFile);

        for (MarketItem item : marketItems.values()) {
            data.set("prices." + item.getMaterial().name() + ".current", item.getCurrentPrice());
            data.set("prices." + item.getMaterial().name() + ".last", item.getLastPrice());
            data.set("prices." + item.getMaterial().name() + ".history", item.getHistory());
        }

        try {
            data.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save market data!");
        }
    }

    public void loadCurrentPrices() {
        File dataFile = new File(plugin.getDataFolder(), "data.yml");
        if (!dataFile.exists()) return;

        FileConfiguration data = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection section = data.getConfigurationSection("prices");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            try {
                Material material = Material.valueOf(key);
                MarketItem item = marketItems.get(material);
                if (item != null) {
                    item.setCurrentPrice(data.getDouble("prices." + key + ".current"));
                    item.setLastPrice(data.getDouble("prices." + key + ".last"));
                    List<Double> history = data.getDoubleList("prices." + key + ".history");
                    if (history != null && !history.isEmpty()) {
                        item.setHistory(new ArrayList<>(history));
                    }
                }
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public void updatePrices() {
        for (MarketItem item : marketItems.values()) {
            double changePercent = 2 * item.getVolatility() * random.nextDouble();
            if (changePercent > item.getVolatility()) {
                changePercent -= (2 * item.getVolatility());
            }
            
            double changeAmount = item.getCurrentPrice() * changePercent;
            double newPrice = item.getCurrentPrice() + changeAmount;

            // Clamp prices
            if (newPrice < item.getMinPrice()) newPrice = item.getMinPrice();
            if (newPrice > item.getMaxPrice()) newPrice = item.getMaxPrice();

            item.setLastPrice(item.getCurrentPrice());
            item.setCurrentPrice(newPrice);
            item.addHistory(newPrice);
        }
    }

    public Map<Material, MarketItem> getMarketItems() {
        return marketItems;
    }

    public static class MarketItem {
        private final Material material;
        private final double minPrice;
        private final double maxPrice;
        private final double volatility;
        private double currentPrice;
        private double lastPrice;
        private List<Double> history = new ArrayList<>();

        public MarketItem(Material material, double basePrice, double minPrice, double maxPrice, double volatility) {
            this.material = material;
            this.currentPrice = basePrice;
            this.lastPrice = basePrice;
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
            this.volatility = volatility;
            this.history.add(basePrice);
        }

        public Material getMaterial() { return material; }
        public double getCurrentPrice() { return currentPrice; }
        public void setCurrentPrice(double currentPrice) { this.currentPrice = currentPrice; }
        public double getLastPrice() { return lastPrice; }
        public void setLastPrice(double lastPrice) { this.lastPrice = lastPrice; }
        public double getMinPrice() { return minPrice; }
        public double getMaxPrice() { return maxPrice; }
        public double getVolatility() { return volatility; }

        public List<Double> getHistory() { return history; }
        public void setHistory(List<Double> history) { this.history = history; }
        
        public void addHistory(double price) {
            history.add(price);
            if (history.size() > 10) { // Keep last 10
                history.remove(0);
            }
        }

        public PriceTrend getTrend() {
            if (currentPrice > lastPrice) return PriceTrend.UP;
            if (currentPrice < lastPrice) return PriceTrend.DOWN;
            return PriceTrend.STABLE;
        }
    }

    public enum PriceTrend {
        UP, DOWN, STABLE
    }
}
