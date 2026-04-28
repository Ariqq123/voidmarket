package com.azreyzaako.voidmarket.manager;

import com.azreyzaako.voidmarket.VoidMarket;
import de.oliver.fancynpcs.api.events.NpcInteractEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class FancyNpcListener implements Listener {

    private final VoidMarket plugin;

    public FancyNpcListener(VoidMarket plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onNpcInteract(NpcInteractEvent event) {
        // We can check for a specific name or tag if needed
        if (event.getNpc().getData().getName().equalsIgnoreCase("Void Merchant") || 
            event.getNpc().getData().getName().contains("VoidMarket")) {
            
            new com.azreyzaako.voidmarket.gui.MarketGui(plugin, event.getPlayer()).open();
        }
    }
}
