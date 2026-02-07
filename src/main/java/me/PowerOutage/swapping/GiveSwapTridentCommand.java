package me.PowerOutage.swapping;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class GiveSwapTridentCommand implements CommandExecutor {

    private final NamespacedKey SWAP_KEY =
            new NamespacedKey(Swapping.getInstance(), "swap_trident");

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        ItemStack trident = new ItemStack(Material.TRIDENT);
        ItemMeta meta = trident.getItemMeta();

        meta.displayName(Component.text("Trident of Swapping"));

        // Marks it as a swap trident
        meta.getPersistentDataContainer().set(
                SWAP_KEY,
                PersistentDataType.INTEGER,
                1
        );

        trident.setItemMeta(meta);
        player.getInventory().addItem(trident);

        player.sendMessage(Component.text("You received a Trident of Swapping."));
        return true;
    }
}
