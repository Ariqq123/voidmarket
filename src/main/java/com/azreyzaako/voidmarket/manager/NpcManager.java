package com.azreyzaako.voidmarket.manager;

import com.azreyzaako.voidmarket.VoidMarket;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class NpcManager implements Listener {

    private final VoidMarket plugin;
    private final List<UUID> npcIds = new ArrayList<>();

    public NpcManager(VoidMarket plugin) {
        this.plugin = plugin;
        loadNpcs();
    }

    public void spawnMerchant(Location loc) {
        Villager villager = (Villager) loc.getWorld().spawnEntity(loc, EntityType.VILLAGER);
        villager.setCustomName("§d§lVoid Merchant");
        villager.setCustomNameVisible(true);
        villager.setInvulnerable(true);
        villager.setAI(false);
        villager.setSilent(true);
        villager.setProfession(Villager.Profession.LIBRARIAN);
        
        npcIds.add(villager.getUniqueId());
        saveNpcs();
    }

    public void removeAll() {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (npcIds.contains(entity.getUniqueId())) {
                    entity.remove();
                }
            }
        }
        npcIds.clear();
        saveNpcs();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEntityEvent event) {
        if (npcIds.contains(event.getRightClicked().getUniqueId())) {
            event.setCancelled(true);
            new com.azreyzaako.voidmarket.gui.MarketGui(plugin, event.getPlayer()).open();
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onInteractAt(PlayerInteractAtEntityEvent event) {
        if (npcIds.contains(event.getRightClicked().getUniqueId())) {
            event.setCancelled(true);
            new com.azreyzaako.voidmarket.gui.MarketGui(plugin, event.getPlayer()).open();
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onDamage(EntityDamageEvent event) {
        if (npcIds.contains(event.getEntity().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    private void saveNpcs() {
        File dataFile = new File(plugin.getDataFolder(), "data.yml");
        FileConfiguration data = YamlConfiguration.loadConfiguration(dataFile);
        
        List<String> ids = new ArrayList<>();
        for (UUID uuid : npcIds) ids.add(uuid.toString());
        data.set("npcs", ids);
        
        try {
            data.save(dataFile);
        } catch (IOException ignored) {}
    }

    private void loadNpcs() {
        File dataFile = new File(plugin.getDataFolder(), "data.yml");
        if (!dataFile.exists()) return;
        
        FileConfiguration data = YamlConfiguration.loadConfiguration(dataFile);
        List<String> ids = data.getStringList("npcs");
        for (String s : ids) npcIds.add(UUID.fromString(s));
    }
}
