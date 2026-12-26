package net.enthusia.hero;

import static org.mockito.Mockito.*;

import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;

public class SchedulerTest {
  public static void main(String[] args) throws Exception {
    if (!HeroOffers.supports("26.3") || !HeroOffers.supports("26.4.1")
        || HeroOffers.supports("26.4") || HeroOffers.supports("26.4.10")
        || HeroOffers.supports("26.5")) throw new AssertionError("Unexpected runtime support");
    SharedConstants.tryDetectVersion();
    Bootstrap.bootStrap();
    var config = new GlobalConfiguration();
    config.misc = config.new Misc();
    var global = mockStatic(GlobalConfiguration.class);
    global.when(GlobalConfiguration::get).thenReturn(config);
    var v = mock(Villager.class);
    var p =
        mock(
            net.minecraft.server.level.ServerPlayer.class,
            i ->
                i.getMethod().getName().matches("tickEffects|getEffect|addEffect")
                    ? i.callRealMethod()
                    : RETURNS_DEFAULTS.answer(i));
    var level = mock(net.minecraft.world.level.Level.class);
    when(v.level()).thenReturn(level);
    var offers = new MerchantOffers();
    var cost = mock(ItemCost.class);
    var stack = mock(ItemStack.class);
    when(cost.count()).thenReturn(20);
    when(cost.itemStack()).thenReturn(stack);
    when(stack.getCount()).thenReturn(20);
    when(stack.getMaxStackSize()).thenReturn(64);
    when(stack.copyWithCount(anyInt()))
        .thenAnswer(
            i -> {
              ItemStack copy = mock(ItemStack.class);
              int count = i.getArgument(0);
              when(copy.getCount()).thenReturn(count);
              return copy;
            });
    var offer = new MerchantOffer(cost, mock(ItemStack.class), 12, 1, .05f);
    offers.add(offer);
    when(v.getOffers()).thenReturn(offers);
    doCallRealMethod().when(v).updateSpecialPrices(p);
    var living = net.minecraft.world.entity.LivingEntity.class;
    var effects = new java.util.HashMap<Object, MobEffectInstance>();
    var hero = MobEffects.HERO_OF_THE_VILLAGE;
    var effect = new MobEffectInstance(hero, 2, 0);
    when(p.canBeAffected(effect)).thenReturn(true);
    for (var name : new String[] {"activeEffects", "deferredEffectUpdates"}) {
      var field = living.getDeclaredField(name);
      field.setAccessible(true);
      field.set(p, name.equals("activeEffects") ? effects : new java.util.ArrayDeque<>());
    }
    var server = mock(net.minecraft.server.level.ServerLevel.class);
    when(p.level()).thenReturn(server);
    var tick = living.getDeclaredMethod("tickEffects");
    tick.setAccessible(true);
    var start = Villager.class.getDeclaredMethod("startTrading", Player.class);
    start.setAccessible(true);
    var data = mock(net.minecraft.world.entity.npc.villager.VillagerData.class);
    when(v.getVillagerData()).thenReturn(data);
    var menu = mock(net.minecraft.world.inventory.MerchantMenu.class);
    var evt = mock(org.bukkit.event.entity.EntityPotionEffectEvent.class);
    try (var factory = mockStatic(org.bukkit.craftbukkit.event.CraftEventFactory.class)) {
      factory
          .when(
              () ->
                  org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPotionEffectChangeEvent(
                      p,
                      effect,
                      null,
                      org.bukkit.event.entity.EntityPotionEffectEvent.Cause.EXPIRATION))
          .thenReturn(evt);
      start.invoke(v, p);
      p.containerMenu = menu;
      when(v.getTradingPlayer()).thenReturn(p);
      var view = mock(org.bukkit.craftbukkit.inventory.view.CraftMerchantView.class);
      var merchant = mock(org.bukkit.craftbukkit.inventory.CraftMerchant.class);
      when(menu.getBukkitView()).thenReturn(view);
      when(view.getMerchant()).thenReturn(merchant);
      when(merchant.getMerchant()).thenReturn(v);
      var cause = org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN;
      factory
          .when(
              () ->
                  org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPotionEffectChangeEvent(
                      eq(p), isNull(), eq(effect), isNull(), eq(cause), isNull(), anyBoolean()))
          .thenReturn(evt);
      var craft = mock(org.bukkit.craftbukkit.entity.CraftPlayer.class);
      when(craft.getHandle()).thenReturn(p);
      when(craft.isOnline()).thenReturn(true);
      var scheduler = mock(io.papermc.paper.threadedregions.scheduler.EntityScheduler.class);
      when(craft.getScheduler()).thenReturn(scheduler);
      var plugin = mock(org.bukkit.plugin.Plugin.class);
      var listener = new HeroPriceListener(plugin);
      var sent = new java.util.ArrayList<Integer>();
      doAnswer(
              inv -> {
                sent.add(((MerchantOffers) inv.getArgument(1)).get(0).getCostA().getCount());
                return null;
              })
          .when(p)
          .sendMerchantOffers(anyInt(), any(), anyInt(), anyInt(), anyBoolean(), anyBoolean());
      var tasks = new java.util.ArrayDeque<Runnable>();
      doAnswer(
              a -> {
                java.util.function.Consumer<?> action = a.getArgument(1);
                tasks.add(() -> action.accept(null));
                return null;
              })
          .when(scheduler)
          .run(eq(plugin), any(), isNull());
      listener.schedule(craft);
      tasks.remove().run();
      verify(menu, never()).updateSellItem();
      listener.schedule(craft);
      if (!p.addEffect(effect, null, cause) || p.getEffect(hero) != effect)
        throw new AssertionError("effect");
      p.containerMenu = null;
      HeroOfferRefresh.refresh(p, menu);
      p.containerMenu = mock(net.minecraft.world.inventory.MerchantMenu.class);
      HeroOfferRefresh.refresh(p, menu);
      p.containerMenu = menu;
      when(v.getTradingPlayer()).thenReturn(mock(Player.class));
      HeroOfferRefresh.refresh(p, menu);
      when(v.getTradingPlayer()).thenReturn(p);
      when(v.isRemoved()).thenReturn(true);
      HeroOfferRefresh.refresh(p, menu);
      when(v.isRemoved()).thenReturn(false);
      when(merchant.getMerchant()).thenReturn(mock(Merchant.class));
      HeroOfferRefresh.refresh(p, menu);
      when(merchant.getMerchant()).thenReturn(v);
      verify(menu, never()).updateSellItem();
      System.out.println("PASS closed, switched, other customer, removed, custom merchant");
      System.out.println("Gained Hero I, open price=" + offer.getCostA().getCount());
      tasks.remove().run();
      if (offer.getCostA().getCount() != 14) throw new AssertionError("initial");
      tick.invoke(p);
      listener.schedule(craft);
      tick.invoke(p);
      if (p.getEffect(hero) != null) throw new AssertionError("still active");
      System.out.println("Expired, menu open: " + offer.getCostA().getCount());
      tasks.remove().run();
      if (offer.getCostA().getCount() != 20) throw new AssertionError("expiration");
      verify(menu, times(2)).updateSellItem();
      if (!sent.equals(java.util.List.of(14, 20)) || offer.getUses() != 0 || offer.getDemand() != 0)
        throw new AssertionError("offer sync: " + sent);
      listener.schedule(craft);
      effects.put(hero, effect);
      when(craft.isOnline()).thenReturn(false);
      tasks.remove().run();
      verify(menu, times(2)).updateSellItem();
      effects.clear();
      System.out.println("PASS 20 -> 14 -> 20, no restock");
      p.containerMenu = null;
      when(v.getTradingPlayer()).thenReturn(null);
      start.invoke(v, p);
      if (!tasks.isEmpty()) throw new AssertionError("pending callbacks");
      System.out.println("Reopened: " + offer.getCostA().getCount());
      if (offer.getCostA().getCount() != 20) throw new AssertionError("reopen");
    }
  }
}
