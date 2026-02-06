package me.PowerOutage.swapping;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.EnumSet;
import java.util.Set;

public class SwappingTrident implements Listener {

    private final NamespacedKey key =
            new NamespacedKey(Swapping.getInstance(), "swap_trident");

    private final Set<EntityType> livingWhitelist = EnumSet.of(
            EntityType.PLAYER,
            EntityType.ZOMBIE,
            EntityType.SKELETON,
            EntityType.CREEPER,
            EntityType.SPIDER,
            EntityType.COW,
            EntityType.PIG,
            EntityType.CHICKEN,
            EntityType.SHEEP,
            EntityType.VILLAGER
    );

    private final Set<EntityType> projectileWhitelist = EnumSet.of(
            EntityType.ENDER_PEARL,
            EntityType.SNOWBALL,
            EntityType.EGG,
            EntityType.TRIDENT
    );

    // Particle trail on trident while flying
    @EventHandler
    public void onTridentLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Trident trident)) return;
        if (!(trident.getShooter() instanceof Player)) return;

        if (!trident.getItemStack().hasItemMeta()) return;
        if (!trident.getItemStack().getItemMeta()
                .getPersistentDataContainer()
                .has(key, PersistentDataType.INTEGER)) return;

        // Create a repeating task for particle trail
        new BukkitRunnable() {
            @Override
            public void run() {
                if (trident.isDead() || !trident.isValid()) {
                    cancel();
                    return;
                }
                Location loc = trident.getLocation();
                loc.getWorld().spawnParticle(Particle.PORTAL, loc, 5, 0.1, 0.1, 0.1, 0.05);
            }
        }.runTaskTimer(Swapping.getInstance(), 0L, 1L); // 1 tick interval for smooth trail
    }

    @EventHandler
    public void onTridentHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Trident trident)) return;
        if (!(trident.getShooter() instanceof Player shooter)) return;

        if (!trident.getItemStack().hasItemMeta()) return;
        if (!trident.getItemStack().getItemMeta()
                .getPersistentDataContainer()
                .has(key, PersistentDataType.INTEGER)) return;

        if (!shooter.getWorld().equals(event.getEntity().getWorld())) return;

        Entity hit = event.getHitEntity();
        if (hit == null) return;

        Location shooterLoc = shooter.getLocation();
        Location targetLoc = hit.getLocation();

        if (hit instanceof LivingEntity living && livingWhitelist.contains(living.getType())) {
            if (living.isDead()) return;

            spawnSwapEffect(shooterLoc);
            spawnSwapEffect(targetLoc);

            shooter.teleport(targetLoc);
            living.teleport(shooterLoc);

            playSwapSound(shooter);
            playSwapSound(living);
        } else if (projectileWhitelist.contains(hit.getType())) {
            spawnSwapEffect(shooterLoc);
            spawnSwapEffect(targetLoc);

            shooter.teleport(targetLoc);
            hit.teleport(shooterLoc);

            playSwapSound(shooter);
        }
    }

    private void spawnSwapEffect(Location loc) {
        loc.getWorld().spawnParticle(Particle.PORTAL, loc.add(0,1,0), 30, 0.5, 1, 0.5, 0.1);
    }


    private void playSwapSound(Entity entity) {
        entity.getWorld().playSound(entity.getLocation(), Sound.ENTITY_SHULKER_TELEPORT, 1f, 1f);
    }
}
