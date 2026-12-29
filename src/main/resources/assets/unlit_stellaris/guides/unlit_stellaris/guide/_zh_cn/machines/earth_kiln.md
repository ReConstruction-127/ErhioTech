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
---

# 土窑

土窑占地 3×3，高 4 格。先搭底座，在正面第二层中央放置土窑控制器，再按图搭好泥砖墙、楼梯和台阶。注意楼梯的朝向和墙柱的连接。

可用[木槽](../wooden_trough.md)把 8 块泥土和一桶水调成 8 块泥巴，再加小麦合成泥坯，做成泥砖。

## 两仓搭法

准备 1 个土窑控制器、2 个土窑仓、1 个燃料输入端口、8 个泥砖、7 个泥砖墙、7 个泥砖楼梯和 2 个泥砖台阶。图中的两个仓位于底层正面的左右两角，燃料输入端口紧挨其中一个仓的后方。

底层左右两列共 6 个可选位置。安装 1 个燃料输入端口和 2～4 个土窑仓，其余位置用泥砖补齐。改建旧窑时，把其中一块泥砖换成燃料输入端口即可。

<GameScene zoom="3" interactive={true}>
    <ImportStructure src="/structures/machine/earth_kiln.nbt"></ImportStructure>
</GameScene>

## 制作控制器和土窑仓

<Recipe id="unlit_stellaris:crafting/shaped/workbench/earth_kiln_controller"></Recipe>

<Recipe id="unlit_stellaris:crafting/shaped/workbench/earth_kiln_bus"></Recipe>

## 装料和取物

打开控制器查看结构和运行状态。原料放入土窑仓，成品也从仓里取。给下一炉成品留出空位。

## 添加燃料

JEI 配方页下方标有“需要燃料”时，请给燃料输入端口添加燃料。
如果配方需要燃烧时间，请把熔炉燃料放入燃料输入端口。1 个木炭在普通倍率下可加工 80 秒，在 10 倍消耗下可加工 8 秒。停机时保留余量，下一炉接着用。缺少燃料时加工暂停，补充后继续。

烧陶、烧砖和烤面包时，把原料放进土窑仓，燃料单独放进燃料输入端口。

## 制炭

请先用坑窑制炭。当前土窑制炭配方没有产物，投入原木和干草束会损失材料。

## 烧陶和烧砖

- 4 个干耐火泥砖坯烧 90 秒，得到 4 个耐火砖。
- 2 个同种干坯烧 75 秒，得到 2 件对应的陶器。可烧陶罐、陶坩埚、陶鼓风管、锭模和工具模。通用模坯需要先压印再晾干。
- 先用砖模制作黏土砖。8 个黏土砖烧 8 秒，得到 8 个红砖。

<Recipe id="unlit_stellaris:crafting/shapeless/clay_brick"></Recipe>

## 烤面包

用石磨磨 4 个小麦，把得到的 8 份小麦粉放进土窑仓，45 秒后得到 4 个面包。小麦不能再直接合成面包。