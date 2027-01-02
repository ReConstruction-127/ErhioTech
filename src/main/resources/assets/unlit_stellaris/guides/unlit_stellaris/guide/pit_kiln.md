---
navigation:
    title: "Pit Kiln"
    icon: unlit_stellaris:ceramic_pot
    position: 16
item_ids:
    - unlit_stellaris:ceramic_pot
    - unlit_stellaris:ceramic_crucible
    - unlit_stellaris:ceramic_tuyere
    - unlit_stellaris:ceramic_ingot_mold
    - unlit_stellaris:ceramic_pickaxe_mold
    - unlit_stellaris:ceramic_axe_mold
    - unlit_stellaris:ceramic_hammer_mold
    - unlit_stellaris:ceramic_shovel_mold
    - unlit_stellaris:ceramic_hoe_mold
    - unlit_stellaris:ceramic_sword_mold
    - unlit_stellaris:ceramic_saw_mold
    - unlit_stellaris:firebrick
    - minecraft:charcoal
    - unlit_stellaris:charcoal_roasted_chicken
---

# Pit Kiln

## Load the pit

Dig a one-block pit with dirt or another dirt-type block below and on all four sides. Sneak and right-click the floor with the first item to choose what to fire. Keep sneaking and right-click to add more. Finish loading before you lay down the straw.

## Make charcoal

Load one to four burnable logs. You can mix wood types, but you cannot add pottery. Sneak and right-click to lay down four bundles of straw, then add two more burnable logs as fuel.

After about 2 minutes and 30 seconds, each log under the straw yields one charcoal. The two logs on top burn away. A full kiln uses six logs and yields four charcoal. Furnaces can no longer make charcoal.

## Charcoal-Roasted Chicken

Place one to four raw chicken in the pit. Keep logs and pottery out of this layer. Sneak and right-click to add four straw bundles, then two burnable logs. Light the kiln and wait 60 seconds. Each raw chicken yields one Charcoal-Roasted Chicken. An [earth kiln](machines/earth_kiln.md) cooks one serving in 8 seconds.

Each serving restores 10 hunger and 12 saturation.

## Fire pottery

Load one to four dry pieces. Different shapes can share a kiln. Wet clay and unshaped dry mold blanks cannot be fired. Sneak and right-click to add four bundles of straw, then four logs. Firing takes about two minutes.

## Light and unload

Before lighting, sneak and right-click with an empty hand to take back the last item you placed.

For firing pottery, making charcoal, or roasting chicken, finish adding straw and logs, then right-click with flint in both hands. Each click has a 25% chance to light just that kiln. Fire does not spread. In Survival, each attempt has a separate 50% chance to consume one flint from your main hand.

Right-click with a fire drill or flint and steel. Fire spreads through ready kilns on the same level, including diagonals. The number of kilns lit cannot exceed the tool’s remaining durability. Standing on a burning kiln hurts.

Once the fire goes out, right-click with an empty hand to collect one item at a time. The empty pit can be reused.

Rain and snow do not interrupt firing. Breaking the kiln, floor or any side wall during firing returns the items under the straw but costs all the fuel.

You can fire pots, crucibles, tuyeres, firebricks and molds for ingots, pickaxe heads, axe heads, hammer heads, shovel heads, hoe heads, sword blades and saw blades.

## Smelt ore in the pit

In JEI, check the uses of the ceramic crucible or look up a molten metal’s recipes. The tank on the right shows the yield per batch and holds 360 mB when full.

1. Sneak and right-click the floor of the same kind of dirt pit with one piece of pit smelting fuel. The bottom layer always takes one piece and the top layer always takes three pieces. Both accept only items in the `#unlit_stellaris:pit_smelting_fuels` item tag, which by default contains only charcoal.
2. Keep sneaking and right-click to add an empty ceramic crucible, the crushed ore, and three more pieces of pit smelting fuel, in that order. Then insert a ceramic tuyere at the edge of the pit. Add the ore pieces in any order. Use 2, 4, 6, or 8 pieces of crushed copper ore or crushed tin ore for a single metal. Bronze takes exactly 6 crushed copper ore and 2 crushed tin ore.
3. Before lighting, sneak and right-click with an empty hand to remove the last item you added. Once loaded, light the pit with flint in both hands, a fire drill, or flint and steel. Light each smelting pit individually. Fire cannot spread to or from it.
4. Aim at the tuyere opening and hold right-click with an empty hand to blow air. This costs a small amount of hunger. The four pieces of fuel burn for 90 seconds in total. Copper and bronze need 1,100 °C, and tin needs 1,000 °C. Hold at temperature for 30 seconds for copper or tin, or 45 seconds for bronze. When you stop blowing, the temperature drops. The timer pauses below the required temperature and resumes when the pit heats up again. The pit cools once the fuel runs out.

Every two pieces of a single ore yield one ingot's worth of metal (90 mB). A bronze batch yields four ingots' worth (360 mB). Jade shows molten metal in a read-only 360 mB tank. When the metal solidifies, the tank empties and Jade lists the solid metal and its equivalent volume. Pouring and casting are planned for later. After lighting, breaking the pit returns the empty crucible and tuyere. It also returns the ore if smelting is unfinished. Finished metal is lost when the pit is broken, and fuel is never returned after lighting.

You can also place an empty ceramic crucible on ordinary ground. Wooden tongs, leather bellows, and casting are planned for later.

## Carrying water in a ceramic pot

Fire a dry clay pot, then right-click a water source with the empty ceramic pot. Right-click a spot where you can place water to pour it all out. In Survival, you can refill the empty pot.

A pot holds one bucket (1,000 mB) and withstands temperatures up to 1,000 K. Lava is too hot. Trying to scoop it up displays a warning and leaves the source in place.

Fire a glaze-coated pot with dry pottery to make a glazed pot. See [Ash Glaze and Crude Potash](ash_glaze.md).