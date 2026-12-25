package net.enthusia.hero;

import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import org.bukkit.craftbukkit.inventory.CraftMerchant;

final class HeroOfferRefresh {
    static void refresh(Player player, MerchantMenu original) {
        if (original == null || player.containerMenu != original) return;
        if (!(original.getBukkitView().getMerchant() instanceof CraftMerchant merchant)) return;
        if (!(merchant.getMerchant() instanceof Villager villager)) return;
        if (villager.isRemoved() || villager.getTradingPlayer() != player) return;
        villager.updateSpecialPrices(player);
    }
}
