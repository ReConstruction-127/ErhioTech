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
---

# Earth Kiln

The earth kiln has a 3×3 footprint and stands four blocks tall. Build the base first. Place the controller in the center of the front row on the second level. Match the stair directions and wall connections shown below.

Use a [wooden trough](../wooden_trough.md) to turn 8 dirt blocks and one bucket of water into 8 mud blocks. Craft the mud with wheat to make packed mud, then craft mud bricks.

## Two-bin layout

Gather one Earth Kiln Controller, two Earth Kiln Bins, one Fuel Input Port, eight blocks of Mud Bricks, seven Mud Brick Walls, seven Mud Brick Stairs and two Mud Brick Slabs. The example places the bins at the front corners of the base with the port directly behind one bin.

The two sides of the base offer six positions. Install exactly one Fuel Input Port and two to four bins. Fill the remaining positions with Mud Bricks. To upgrade an older kiln, replace one of these side bricks with the port.

<GameScene zoom="3" interactive={true}>
    <ImportStructure src="/structures/machine/earth_kiln.nbt"></ImportStructure>
</GameScene>

## Crafting the controller and bins

<Recipe id="unlit_stellaris:crafting/shaped/workbench/earth_kiln_controller"></Recipe>

<Recipe id="unlit_stellaris:crafting/shaped/workbench/earth_kiln_bus"></Recipe>

## Loading and unloading

Open the controller to check the structure and operating status. Put ingredients into the bins and collect products from them. Leave room for the next batch.

## Adding fuel

Look for “Requires fuel” below the recipe in JEI.
Put furnace fuel in the Fuel Input Port for recipes that use burn time. One charcoal supplies 80 seconds at the normal rate or 8 seconds at 10×. Unused time carries over to the next batch. If the kiln runs out, add more fuel to resume.

For pottery, bricks and bread, put the ingredients in a bin and the fuel in the Fuel Input Port.

## Making charcoal

Use the pit kiln for charcoal. The current earth kiln charcoal recipe has no output and can waste your logs and straw.

## Firing pottery and bricks

- Fire four dry firebricks for 90 seconds to get four firebricks.
- Fire two dry pieces of the same kind for 75 seconds to get two finished pieces. Pots, crucibles, tuyeres, ingot molds and tool molds are supported. Imprint mold blanks before drying them.
- Fire eight clay bricks for 8 seconds to get eight bricks. Shape the clay first using a brick mold.

<Recipe id="unlit_stellaris:crafting/shapeless/clay_brick"></Recipe>

## Baking bread

Mill four wheat into eight portions of wheat flour. Load the flour into a bin. After 45 seconds, collect four loaves of bread. Wheat can no longer be crafted directly into bread.