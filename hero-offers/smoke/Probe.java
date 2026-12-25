package probe;

import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class Probe extends JavaPlugin {
  public void onEnable() {
    var plugin = getServer().getPluginManager().getPlugin("EnthusiaHeroOffers");
    if (!plugin.isEnabled()
        || java.util.Arrays.stream(
                EntityPotionEffectEvent.getHandlerList().getRegisteredListeners())
            .noneMatch(l -> l.getPlugin() == plugin && l.isIgnoringCancelled()))
      throw new AssertionError("listener");
    var world = ((CraftWorld) getServer().getWorlds().getFirst()).getHandle();
    var v = new Villager(EntityTypes.VILLAGER, world);
    var offers = v.getOffers();
    offers.clear();
    var offer =
        new MerchantOffer(
            new ItemCost(Items.EMERALD, 20), new ItemStack(Items.APPLE), 12, 1, 0.05f);
    offers.add(offer);
    var c = new MerchantContainer(v);
    c.setItem(0, new ItemStack(Items.EMERALD, 14));
    if (!c.getItem(2).isEmpty()) throw new AssertionError("full");
    offer.addToSpecialPriceDiff(-6);
    c.updateSellItem();
    if (!c.getItem(2).is(Items.APPLE)) throw new AssertionError("discount");
    offer.resetSpecialPriceDiff();
    c.updateSellItem();
    if (!c.getItem(2).isEmpty() || c.getItem(0).getCount() != 14 || offer.getUses() != 0)
      throw new AssertionError("expiry");
    getLogger()
        .info("PASS registration, payment preserved, result unavailable / available / unavailable");
  }
}
