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
            EntityType.VILLAGER,
            EntityType.IRON_GOLEM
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
        // Number of ticks for the smoke expansion
        int duration = 10;
        // Max radius of the smoke circle
        double maxRadius = 1.5;

        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                if (tick > duration) {
                    cancel();
                    return;
                }

                double radius = (maxRadius / duration) * tick; // expand gradually

                // Spawn particles in a circle around the entity
                for (double angle = 0; angle < 360; angle += 20) {
                    double rad = Math.toRadians(angle);
                    double x = Math.cos(rad) * radius;
                    double z = Math.sin(rad) * radius;
                    Location particleLoc = loc.clone().add(x, 1, z);
                    loc.getWorld().spawnParticle(Particle.LARGE_SMOKE, particleLoc, 2, 0, 0, 0, 0.02);
                    loc.getWorld().spawnParticle(Particle.CLOUD, particleLoc, 1, 0, 0, 0, 0.02);
                }

                tick++;
            }
        }.runTaskTimer(Swapping.getInstance(), 0L, 1L); // run every tick
    }




    private void playSwapSound(Entity entity) {
        entity.getWorld().playSound(entity.getLocation(), Sound.ENTITY_SHULKER_TELEPORT, 1f, 1f);
    }
}
