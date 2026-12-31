---
navigation:
    title: "土窑"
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

# 土窑

土窑占地 3×3，高 4 格。先搭底座，在正面第二层中央放置土窑控制器，再按图搭好泥砖墙、楼梯和台阶。注意楼梯的朝向和墙柱的连接。

把一桶水和 8 块泥土放入[木桶](../fermentation_barrel.md)，合盖 30 秒后开盖取出 8 块泥巴，再加小麦合成泥坯，做成泥砖。

## 两仓搭法

准备 1 个土窑控制器、2 个土窑仓、1 个燃料输入端口、8 个泥砖、7 个泥砖墙、7 个泥砖楼梯和 2 个泥砖台阶。图中的两个仓位于底层正面的左右两角，燃料输入端口紧挨其中一个仓的后方。

底层左右两列共 6 个可选位置。安装 1 个燃料输入端口和 2～4 个土窑仓，其余位置用泥砖补齐。改建旧窑时，把其中一块泥砖换成燃料输入端口即可。

<GameScene zoom="3" interactive={true}>
    <ImportStructure src="/structures/machine/earth_kiln.nbt"></ImportStructure>
</GameScene>

## 制作控制器和土窑仓

<Recipe id="unlit_stellaris:crafting/shaped/workbench/earth_kiln_controller"></Recipe>

<Recipe id="unlit_stellaris:crafting/shaped/workbench/earth_kiln_bus"></Recipe>

## 第一次烧窑

1. 打开控制器，确认土窑已经成型。
2. 打开底层的**燃料输入端口**，放入 1 个木炭。放在土窑仓里的木炭不会给窑供火。
3. 把 1 个黏土砖放进**土窑仓**，给成品留出空位。4 秒后从仓里取出 1 个红砖。

## 一份燃料能烧多久

土窑按普通熔炉的燃烧时间消耗燃料。1 个煤炭或木炭能供火 80 秒，1 块普通木板能供火 15 秒。烧完上面那块砖，木炭还剩 76 秒火力。停机时不消耗，换配方或重新进入世界后也能接着用。

**缺少燃料时，直接往端口补燃料即可。** 例如，从没有余火的土窑开始，烧一批耐火砖需要 20 秒。先放 1 块木板，烧到 15 秒时会暂停。再放 1 块木板，继续烧 5 秒就能取砖，还剩 10 秒火力。

端口只有一格，一次只能放一种燃料。使用熔岩桶时一次放 1 桶，点燃后空桶留在原位。先取走空桶，才能添加下一份燃料。

## 制炭

把 4 根可燃原木和 1 个干草束放进土窑仓，40 秒后取出 10 个木炭。制炭时燃料输入端口可以留空。

## 烧陶和烧砖

- 2 个干耐火泥砖坯烧 20 秒，得到 2 个耐火砖。
- 1 个干坯烧 16 秒，得到 1 件对应的陶器。可烧陶罐、陶坩埚、陶鼓风管、锭模和工具模。通用模坯需要先压印再晾干。
- 先用砖模制作黏土砖。每个黏土砖烧 4 秒，得到 1 个红砖。1 个木炭够连续烧 20 个红砖。

<Recipe id="unlit_stellaris:crafting/shapeless/clay_brick"></Recipe>

## 炭香窑鸡

给燃料输入端口添燃料，把 1 个生鸡肉放进土窑仓，烤 8 秒得到 1 份炭香窑鸡。1 个木炭够连续烤 10 份。

## 烤面包

用石磨磨 1 个小麦得到 2 份小麦粉，在木槽中加入 250 mB 水揉成面团，耗时 10 秒。用[木桶](../fermentation_barrel.md)发酵后，把发酵面团放进土窑仓，烤 8 秒得到 1 个面包。小麦不能再直接合成面包。