---
navigation:
    title: "Earth Kiln"
    icon: mmcr:earth_kiln_controller
    parent: machines.md
    position: 2
item_ids:
    - mmcr:earth_kiln_controller
    - mmcr:earth_kiln_bus
    - mmcr:fuel_input_port
    - unlit_stellaris:dough
    - minecraft:bread
---

# Earth Kiln

The earth kiln has a 3×3 footprint and stands four blocks tall. Build the base first. Place the controller in the center of the front row on the second level. Match the stair directions and wall connections shown below.

Put one bucket of water and 8 dirt blocks into a [wooden barrel](../fermentation_barrel.md). Close the lid for 30 seconds, then open it to collect 8 mud blocks. Craft the mud with wheat to make packed mud, then craft mud bricks.

## Two-bin layout

Gather one Earth Kiln Controller, two Earth Kiln Bins, one Fuel Input Port, eight blocks of Mud Bricks, seven Mud Brick Walls, seven Mud Brick Stairs and two Mud Brick Slabs. The example places the bins at the front corners of the base with the port directly behind one bin.

The two sides of the base offer six positions. Install exactly one Fuel Input Port and two to four bins. Fill the remaining positions with Mud Bricks. To upgrade an older kiln, replace one of these side bricks with the port.

<GameScene zoom="3" interactive={true}>
    <ImportStructure src="/structures/machine/earth_kiln.nbt"></ImportStructure>
</GameScene>

## Crafting the controller and bins

<Recipe id="unlit_stellaris:crafting/shaped/workbench/earth_kiln_controller"></Recipe>

<Recipe id="unlit_stellaris:crafting/shaped/workbench/earth_kiln_bus"></Recipe>

## Firing your first brick

1. Open the controller and check that the kiln is assembled.
2. Open the **Fuel Input Port** at the base and add one piece of charcoal. Charcoal in an Earth Kiln Bin cannot fuel the kiln.
3. Put one clay brick in an **Earth Kiln Bin** and leave room for the product. After 4 seconds, collect one brick from a bin.

## How long fuel lasts

The kiln uses standard furnace burn times. One piece of coal or charcoal lasts 80 seconds, and one ordinary wooden plank lasts 15 seconds. After firing your first brick, you have 76 seconds left. The kiln uses no fuel while idle. Unused burn time carries over when you switch recipes or reload the world.

**If the kiln pauses for lack of fuel, add more to the port.** For example, a batch of firebricks takes 20 seconds. Starting with no stored burn time, one plank lasts for the first 15 seconds. Add another plank to finish the last 5 seconds and save 10 seconds for the next batch.

The port has one slot and takes one type of fuel at a time. Insert lava buckets one at a time. The empty bucket stays in the slot when the lava starts burning. Remove it before adding more fuel.

## Making charcoal

Put four burnable logs and one straw bundle in the bins. Collect 10 charcoal after 40 seconds. You can leave the Fuel Input Port empty for this recipe.

## Firing pottery and bricks

- Fire two dry firebricks for 20 seconds to get two firebricks.
- Fire one dry piece for 16 seconds to get one finished piece. Pots, crucibles, tuyeres, ingot molds and tool molds are supported. Imprint mold blanks before drying them.
- Shape clay with a brick mold. Each clay brick takes 4 seconds to fire into one brick. One piece of charcoal lasts for 20 bricks.

<Recipe id="unlit_stellaris:crafting/shapeless/clay_brick"></Recipe>

## Charcoal-Roasted Chicken

Add fuel to the Fuel Input Port and put one raw chicken in an Earth Kiln Bin. After 8 seconds, collect one Charcoal-Roasted Chicken. One piece of charcoal lasts for 10 servings.

## Baking bread

Mill one wheat into two portions of wheat flour. Knead both portions with 250 mB of water in a wooden trough for 10 seconds, then ferment the dough in a wooden barrel. Load the fermented dough into a bin and bake for 8 seconds to get one loaf. Wheat can no longer be crafted directly into bread.