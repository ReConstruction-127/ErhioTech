---
navigation:
    title: "Earth Kiln"
    icon: mmcr:earth_kiln_controller
    parent: machines.md
    position: 2
item_ids:
    - mmcr:earth_kiln_controller
    - mmcr:earth_kiln_bus
---

# Earth Kiln

The earth kiln has a 3×3 footprint and stands four blocks tall. Build the base first. Place the controller in the center of the front row on the second level. Match the stair directions and wall connections shown below.

## Two-bin layout

Gather one Earth Kiln Controller, two Earth Kiln Bins, nine Mud Bricks blocks, seven Mud Brick Walls, seven Mud Brick Stairs and two Mud Brick Slabs. The example places the bins at the two front corners of the base.

The left and right rows of the base have six possible bin positions. Use two to four bins in total. Fill the remaining positions with Mud Bricks. Each extra bin replaces one block of Mud Bricks.

<GameScene zoom="3" interactive={true}>
    <ImportStructure src="/structures/machine/earth_kiln.nbt"></ImportStructure>
</GameScene>

## Crafting the controller and bins

<Recipe id="unlit_stellaris:crafting/shaped/workbench/earth_kiln_controller"></Recipe>

<Recipe id="unlit_stellaris:crafting/shaped/workbench/earth_kiln_bus"></Recipe>

## Loading and unloading

Open the controller to check the structure and operating status. Put ingredients into the bins and collect products from them. Each bin supports both input and output. Leave room for products. If a formed kiln reports missing inputs, check the ingredients and quantities in the bins.

## Making charcoal

Load eight burnable logs and two straw bundles. After 180 seconds, collect ten charcoal. Use the charcoal to fire pottery and bricks or cook food.

## Firing pottery and bricks

Each of the following batches uses one charcoal.

- Fire four dry firebricks for 90 seconds to get four firebricks.
- Fire two dry pieces of the same kind for 75 seconds to get two finished pieces. Pots, crucibles, tuyeres, ingot molds and tool molds are supported. Imprint mold blanks before drying them.
- Fire eight clay balls for 60 seconds to get eight bricks. Furnaces can no longer smelt clay balls into bricks.

## Baking bread and cooking chicken

Mill four wheat into eight portions of wheat flour. Put the flour straight into a bin with one charcoal. After 45 seconds, collect four loaves of bread. Wheat can no longer be crafted directly into bread.

Cook four raw chicken with one charcoal for 45 seconds to get four servings of Charcoal-Roasted Chicken. Each restores 10 hunger and 12 saturation. For smaller batches, roast one to four raw chicken in a pit kiln.