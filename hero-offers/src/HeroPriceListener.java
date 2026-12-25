package net.enthusia.hero;

import net.minecraft.world.inventory.MerchantMenu;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;

final class HeroPriceListener implements Listener {
    private final Plugin plugin;

    HeroPriceListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void effectChanged(EntityPotionEffectEvent event) {
        if (!(event.getEntity() instanceof CraftPlayer player)
                || !PotionEffectType.HERO_OF_THE_VILLAGE.equals(event.getModifiedType())) return;
        schedule(player);
    }

    void schedule(CraftPlayer player) {
        var handle = player.getHandle();
        var before = amplifier(handle);
        if (!(handle.containerMenu instanceof MerchantMenu menu)) return;
        // The effect map is updated after the event returns.
        player.getScheduler().run(plugin, task -> {
            if (player.isOnline() && player.getHandle() == handle && before != amplifier(handle)) {
                HeroOfferRefresh.refresh(handle, menu);
            }
        }, null);
    }

    private static int amplifier(net.minecraft.world.entity.player.Player player) {
        var effect = player.getEffect(net.minecraft.world.effect.MobEffects.HERO_OF_THE_VILLAGE);
        return effect == null ? -1 : effect.getAmplifier();
    }
}
