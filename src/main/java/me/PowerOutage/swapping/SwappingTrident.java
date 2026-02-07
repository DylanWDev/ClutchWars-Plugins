package me.PowerOutage.swapping;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class SwappingTrident implements Listener {

    private static final int DURABILITY_PER_SWAP = 84;

    private final NamespacedKey SWAP_KEY =
            new NamespacedKey(Swapping.getInstance(), "swap_trident");

    private final Set<EntityType> whitelist = EnumSet.of(
            EntityType.PLAYER, EntityType.ZOMBIE, EntityType.SKELETON,
            EntityType.CREEPER, EntityType.SPIDER, EntityType.VILLAGER,
            EntityType.IRON_GOLEM
    );

    @EventHandler
    public void onTridentDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Trident trident)) return;
        if (!(trident.getShooter() instanceof Player shooter)) return;
        if (!(event.getEntity() instanceof LivingEntity target)) return;
        if (!whitelist.contains(target.getType())) return;

        ItemStack stack = trident.getItemStack();
        if (!isSwapTrident(stack)) return;

        target.setNoDamageTicks(0);
        shooter.setNoDamageTicks(0);
        // Locations
        Location shooterLoc = shooter.getLocation();
        Location targetLoc = target.getLocation();

        // Swap
        shooter.teleport(targetLoc);
        target.teleport(shooterLoc);

        // Visuals (Smoke Screen)
        smokeScreen(shooterLoc);
        smokeScreen(targetLoc);

        // Durability Logic
        applyDamageAndUpdate(trident, stack, shooter);
    }

    private void applyDamageAndUpdate(Trident tridentEntity, ItemStack stack, Player shooter) {
        if (!(stack.getItemMeta() instanceof Damageable damageable)) return;

        int newDamage = damageable.getDamage() + DURABILITY_PER_SWAP;
        damageable.setDamage(newDamage);

        // Update Lore to show charges
        updateLore(damageable, newDamage);

        stack.setItemMeta(damageable);
        tridentEntity.setItemStack(stack);

        if (newDamage >= Material.TRIDENT.getMaxDurability()) {
            shooter.getWorld().playSound(shooter.getLocation(), Sound.ENTITY_ITEM_BREAK, 1f, 1f);
            tridentEntity.remove();
        }
    }

    private void updateLore(Damageable meta, int currentDamage) {
        int usesUsed = currentDamage / DURABILITY_PER_SWAP;
        int remaining = Math.max(0, 3 - usesUsed);

        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("Charges: ", NamedTextColor.GRAY)
                .append(Component.text(remaining + "/3", NamedTextColor.GOLD)));

        meta.lore(lore);
    }

    private void smokeScreen(Location loc) {
        // High particle count + large spread = Smoke Screen effect
        loc.getWorld().spawnParticle(
                Particle.CAMPFIRE_COSY_SMOKE, // Thicker than regular smoke
                loc.clone().add(0, 1, 0),    // Center at torso height
                100,                         // High count for "screen" effect
                0.8, 1.2, 0.8,               // Wide spread
                0.02                         // Very low speed so it lingers
        );

        loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 0.5f, 1.5f);
        loc.getWorld().playSound(loc, Sound.ENTITY_SHULKER_TELEPORT, 1.0f, 1.0f);
    }

    private boolean isSwapTrident(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta()
                .getPersistentDataContainer()
                .has(SWAP_KEY, PersistentDataType.INTEGER);
    }
}