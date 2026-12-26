package net.enthusia.hero;

import org.bukkit.plugin.java.JavaPlugin;

public final class HeroOffers extends JavaPlugin {
    @Override
    public void onEnable() {
        String version = getServer().getMinecraftVersion();
        if (!version.equals("26.3") && !version.equals("26.4.1")) {
            throw new IllegalStateException("HeroOffers supports Minecraft 26.3 and 26.4.1");
        }
        getServer().getPluginManager().registerEvents(new HeroPriceListener(this), this);
    }
}
