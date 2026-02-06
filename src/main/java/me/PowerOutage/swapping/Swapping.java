package me.PowerOutage.swapping;

import org.bukkit.plugin.java.JavaPlugin;

public final class Swapping extends JavaPlugin {

    private static Swapping instance;

    @Override
    public void onEnable() {
        instance = this;

        // Register listener
        getServer().getPluginManager().registerEvents(
                new SwappingTrident(),
                this
        );

        // Register command
        getCommand("swaptrident")
                .setExecutor(new GiveSwapTridentCommand());
    }

    public static Swapping getInstance() {
        return instance;
    }
}
