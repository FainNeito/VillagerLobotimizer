package net.enthusia.hero;

import org.bukkit.plugin.java.JavaPlugin;

public final class HeroOffers extends JavaPlugin {
    static boolean supports(String version) {
        return "26.3".equals(version) || "26.4.1".equals(version);
    }

    @Override
    public void onEnable() {
        String version = getServer().getMinecraftVersion();
        if (!supports(version)) {
            throw new IllegalStateException("HeroOffers supports Minecraft 26.3 and 26.4.1");
        }
        getServer().getPluginManager().registerEvents(new HeroPriceListener(this), this);
    }
}
