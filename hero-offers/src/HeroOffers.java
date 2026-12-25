package net.enthusia.hero;

import org.bukkit.plugin.java.JavaPlugin;

public final class HeroOffers extends JavaPlugin {
    @Override
    public void onEnable() {
        if (!getServer().getMinecraftVersion().equals("26.3")) {
            throw new IllegalStateException("HeroOffers requires a verified Leaf 26.3 runtime");
        }
        getServer().getPluginManager().registerEvents(new HeroPriceListener(this), this);
    }
}
