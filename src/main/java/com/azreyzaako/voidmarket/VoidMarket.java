package com.azreyzaako.voidmarket;

import com.azreyzaako.voidmarket.commands.VoidMarketCmd;
import com.azreyzaako.voidmarket.manager.MarketManager;
import com.azreyzaako.voidmarket.manager.NpcManager;
import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class VoidMarket extends JavaPlugin {

    private static VoidMarket instance;
    private BukkitAudiences adventure;
    private MarketManager marketManager;
    private NpcManager npcManager;
    private Economy econ = null;
    private long nextUpdateTime;

    @Override
    public void onEnable() {
        instance = this;
        this.adventure = BukkitAudiences.create(this);
        
        if (!setupEconomy()) {
            getLogger().severe(String.format("[%s] - Disabled due to no Vault dependency found!", getDescription().getName()));
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        saveDefaultConfig();
        
        this.marketManager = new MarketManager(this);
        this.marketManager.loadItems();
        
        this.npcManager = new NpcManager(this);
        Bukkit.getPluginManager().registerEvents(npcManager, this);

        if (Bukkit.getPluginManager().getPlugin("FancyNpcs") != null) {
            Bukkit.getPluginManager().registerEvents(new com.azreyzaako.voidmarket.manager.FancyNpcListener(this), this);
            getLogger().info("FancyNpcs integration enabled!");
        }

        // Schedule price updates
        int intervalMinutes = getConfig().getInt("update-interval", 30);
        int intervalTicks = intervalMinutes * 20 * 60;
        this.nextUpdateTime = System.currentTimeMillis() + (intervalMinutes * 60 * 1000L);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            marketManager.updatePrices();
            marketManager.saveCurrentPrices();
            this.nextUpdateTime = System.currentTimeMillis() + (intervalMinutes * 60 * 1000L);
            adventure().all().sendMessage(MiniMessage.miniMessage().deserialize(
                    getConfig().getString("messages.prefix") + getConfig().getString("messages.price-update")
            ));
        }, intervalTicks, intervalTicks);

        getCommand("voidmarket").setExecutor(new VoidMarketCmd(this));

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new com.azreyzaako.voidmarket.manager.PlaceholderManager(this).register();
            getLogger().info("PlaceholderAPI expansion registered!");
        }

        getLogger().info("VoidMarket has been enabled!");
    }

    @Override
    public void onDisable() {
        if (this.marketManager != null) {
            this.marketManager.saveCurrentPrices();
        }
        if (this.adventure != null) {
            this.adventure.close();
            this.adventure = null;
        }
        getLogger().info("VoidMarket has been disabled!");
    }

    public static VoidMarket getInstance() {
        return instance;
    }

    public BukkitAudiences adventure() {
        if (this.adventure == null) {
            throw new IllegalStateException("Tried to access Adventure when the plugin was disabled!");
        }
        return this.adventure;
    }

    public MarketManager getMarketManager() {
        return marketManager;
    }

    public NpcManager getNpcManager() {
        return npcManager;
    }

    public Economy getEconomy() {
        return econ;
    }

    public long getNextUpdateTime() {
        return nextUpdateTime;
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        econ = rsp.getProvider();
        return econ != null;
    }
}
