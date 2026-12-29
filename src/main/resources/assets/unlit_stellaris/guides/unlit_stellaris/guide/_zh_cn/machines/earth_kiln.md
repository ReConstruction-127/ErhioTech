---
navigation:
    title: "土窑"
    icon: mmcr:earth_kiln_controller
    parent: machines.md
    position: 2
item_ids:
    - mmcr:earth_kiln_controller
    - mmcr:earth_kiln_bus
---

# 土窑

土窑占地 3×3，高 4 格。先搭底座，在正面第二层中央放置土窑控制器，再按图搭好泥砖墙、楼梯和台阶。注意楼梯的朝向和墙柱的连接。

## 两仓搭法

准备 1 个土窑控制器、2 个土窑仓、9 个泥砖、7 个泥砖墙、7 个泥砖楼梯和 2 个泥砖台阶。图中的两个仓位于底层正面的左右两角。

底层左右两排共有 6 个可选仓位。整座窑必须装 2～4 个土窑仓，其余位置用泥砖补齐。每加一个仓就少用一个泥砖。

<GameScene zoom="3" interactive={true}>
    <ImportStructure src="/structures/machine/earth_kiln.nbt"></ImportStructure>
</GameScene>

## 制作控制器和土窑仓

<Recipe id="unlit_stellaris:crafting/shaped/workbench/earth_kiln_controller"></Recipe>

<Recipe id="unlit_stellaris:crafting/shaped/workbench/earth_kiln_bus"></Recipe>

## 装料和取物

打开控制器查看结构和运行状态。原料放入土窑仓，成品也从仓里取。每个仓都能收发物品，给成品留出空位。显示“已成型”后仍提示“缺少输入”时，先检查仓里的原料种类和数量。

## 制炭

把 8 根可燃原木和 2 个干草束放入仓内，180 秒后得到 10 个木炭。可以用这批木炭烧陶、烧砖或烤食物。

## 烧陶和烧砖

以下每炉都需要 1 个木炭。

- 4 个干耐火泥砖坯烧 90 秒，得到 4 个耐火砖。
- 2 个同种干坯烧 75 秒，得到 2 件对应的陶器。可烧陶罐、陶坩埚、陶鼓风管、锭模和工具模。通用模坯需要先压印再晾干。
- 8 个黏土球烧 60 秒，得到 8 个红砖。熔炉不能再把黏土球烧成红砖。

## 烤面包和鸡肉

用石磨磨 4 个小麦，把得到的 8 份小麦粉直接和 1 个木炭放进土窑仓，45 秒后得到 4 个面包。小麦不能再直接合成面包。

放入 4 个生鸡肉和 1 个木炭，45 秒后得到 4 份炭香窑鸡。每份恢复 10 点饥饿值和 12 点饱和度。生鸡肉不够一炉时，可以用坑窑烤 1～4 份。