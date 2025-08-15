package com.example.globaldiscount;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * GlobalVillagerDiscount
 * - Listens for Zombie Villager cures
 * - Copies the curing player's villager reputation value to ALL players (online + offline)
 *   so everyone gets the same vanilla discount as the curer, globally.
 *
 * Paper 1.21.8 API is required (uses Villager#getReputation / #setReputation).
 */
public class Main extends JavaPlugin implements Listener {

    private Logger log;

    @Override
    public void onEnable() {
        this.log = getLogger();
        Bukkit.getPluginManager().registerEvents(this, this);
        log.info("GlobalVillagerDiscount enabled.");
    }

    @EventHandler
    public void onZombieVillagerCure(EntityTransformEvent event) {
        if (event.getTransformReason() != EntityTransformEvent.TransformReason.CURED) return;
        if (event.getEntityType() != EntityType.ZOMBIE_VILLAGER) return;
        if (event.getTransformedEntity().getType() != EntityType.VILLAGER) return;

        // Delay 1 tick to ensure Paper has finished applying vanilla reputation changes
        Bukkit.getScheduler().runTask(this, () -> {
            Villager villager = (Villager) event.getTransformedEntity();

            // Try to find the curing player via Paper's transformers list (if available)
            UUID curer = null;
            try {
                // Paper exposes the transformers (often the player who used the golden apple).
                List<LivingEntity> transformers = event.getTransformers();
                if (transformers != null) {
                    curer = transformers.stream()
                            .filter(e -> e.getType() == EntityType.PLAYER)
                            .map(e -> e.getUniqueId())
                            .findFirst()
                            .orElse(null);
                }
            } catch (Throwable ignored) {
                // API differences: if getTransformers() isn't available, we'll fallback below.
            }

            // Fallback: if we couldn't detect the curer, we can't copy their exact value.
            // We'll apply a conservative vanilla-like curing reputation (major_positive) to all players.
            // Vanilla curing grants a strong positive reputation which yields a notable discount.
            Integer valueToApply = null;
            if (curer != null) {
                try {
                    // Copy the exact reputation value the villager has for the curer.
                    int rep = villager.getReputation(curer);
                    valueToApply = rep;
                    log.info("Detected curer reputation value: " + rep + ". Applying to all players.");
                } catch (Throwable t) {
                    log.warning("Could not read curer reputation; falling back to default value. " + t.getMessage());
                }
            }
            if (valueToApply == null) {
                // Fallback default: 25 is close to vanilla curing's major_positive gossip weight.
                valueToApply = 25;
                log.info("Applying default curing reputation value " + valueToApply + " to all players (no curer detected).");
            }

            int applied = 0;
            for (OfflinePlayer op : Bukkit.getOfflinePlayers()) {
                try {
                    villager.setReputation(op.getUniqueId(), valueToApply);
                    applied++;
                } catch (Throwable t) {
                    log.warning("Failed setting reputation for " + op.getName() + ": " + t.getMessage());
                }
            }
            log.info("GlobalVillagerDiscount: applied curing reputation to " + applied + " players for villager at "
                    + villager.getLocation().getBlockX() + ","
                    + villager.getLocation().getBlockY() + ","
                    + villager.getLocation().getBlockZ());
        });
    }
}
