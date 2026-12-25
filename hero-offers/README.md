# EnthusiaHeroOffers 1.0.0

SMP issue 562. This separate plugin targets Leaf 26.3 at 9cb7628. Leave VillagerLobotimizer 1.17.1 installed. No commands, storage, polling, restocking or changes to the parent jar.

## Behavior

Observe non-cancelled Hero changes and check the committed amplifier on the next player tick. Reprice only if the same player still owns the same open villager menu. Delegate to the server for demand, reputation, payment checks and client sync. No price change is expected if demand offsets the discount. Retest before any server upgrade because the bridge uses Mojang internals.

## Verify

Use JDK 25 and Python 3. Create an argument file containing a single -classpath "..." line with the patched server jar, matching API, runtime libraries, Mockito Core 5.20.0, Byte Buddy and Objenesis. Use absolute paths with forward slashes and the platform classpath separator. From a disposable work folder run

    python /path/to/hero-offers/build.py classpath.args . EnthusiaHeroOffers-1.0.0.jar

The runner compiles the plugin separately and tests the packaged classes. With no refresh, gaining Hero I left the open price at 20. With refresh, the server sends 14 then 20 on gain and expiry. The test uses real pricing and effect methods with simulated world, player, menu, event factory and scheduler. It also checks closed and switched menus, changed customers, removed villagers, custom merchants, unchanged effects, logout, uses and demand.

For an isolated local smoke test only, compile smoke/Probe.java with the server classpath and package its class with smoke/plugin.yml and MANIFEST.MF. Load both jars on a fresh local Leaf 26.3 server. The probe checks listener registration and exercises a real MerchantContainer with 14 emeralds as prices change between 20 and 14. Payment stays untouched and the result disappears on expiry. Never deploy the probe.

## Rollout

Stage only EnthusiaHeroOffers-1.0.0.jar on SMP. After startup check plugin enablement and compare one open offer before, during and after Hero without a restock. Confirm the client sees the correct result and payment. A real client and other production plugins are outside the local tests. Roll back by moving only the companion outside plugins before the next boot.
