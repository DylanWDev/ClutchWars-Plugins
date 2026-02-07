package me.PowerOutage.swapping;

import org.bukkit.plugin.java.JavaPlugin;

public final class Swapping extends JavaPlugin {

    private static Swapping instance;

    @Override
    public void onEnable() {
        instance = this;

        getServer().getPluginManager().registerEvents(
                new SwappingTrident(),
                this
        );

        getCommand("tridentofswapping")
                .setExecutor(new GiveSwapTridentCommand());
    }

    public static Swapping getInstance() {
        return instance;
    }
}
