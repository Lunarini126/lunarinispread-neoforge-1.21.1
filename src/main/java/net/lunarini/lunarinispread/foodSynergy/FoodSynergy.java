package net.lunarini.lunarinispread.foodSynergy;

import net.lunarini.lunarinispread.effect.ModEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * 美食羁绊系统
 * 根据玩家吃下的食物类别和数量，触发对应效果
 * 使用 TreeMap(逆序) 确保只触发最高等级效果
 */
public class FoodSynergy {

    // 羁绊规则：Tag -> (数量阈值 -> 效果)，使用 TreeMap 保证降序遍历
    public static final Map<TagKey<Item>, Map<Integer, MobEffectInstance>> SYNERGIES = new HashMap<>();

    static {
        // 🐆 走兽类：羊排系列、东坡肉、香煎骑士牛排
        TagKey<Item> BEAST = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("lunarinispread", "beast"));
        Map<Integer, MobEffectInstance> beastEffects = new TreeMap<>(Comparator.reverseOrder());
        beastEffects.put(2, new MobEffectInstance(ModEffects.BEAST_2_EFFECT, 36000, 0)); // 主味·走兽
        beastEffects.put(1, new MobEffectInstance(ModEffects.BEAST_1_EFFECT, 36000, 0)); // 浅尝·走兽
        SYNERGIES.put(BEAST, beastEffects);

        // 🖤 黑暗料理：黑暗料理、迷之炒菜
        TagKey<Item> DARK = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("lunarinispread", "dark"));
        Map<Integer, MobEffectInstance> darkEffects = new TreeMap<>(Comparator.reverseOrder());
        darkEffects.put(2, new MobEffectInstance(MobEffects.WITHER, 100, 0)); // 凋零
        darkEffects.put(1, new MobEffectInstance(MobEffects.POISON, 100, 0)); // 中毒
        SYNERGIES.put(DARK, darkEffects);

        // 🐠 游鱼类：仰望星空派、刺身系列、红烧鱼
        TagKey<Item> FISH = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("lunarinispread", "fish"));
        Map<Integer, MobEffectInstance> fishEffects = new TreeMap<>(Comparator.reverseOrder());
        fishEffects.put(2, new MobEffectInstance(ModEffects.FISH_2_EFFECT, 36000, 0)); // 主味·游鱼
        fishEffects.put(1, new MobEffectInstance(ModEffects.FISH_1_EFFECT, 36000, 0)); // 浅尝·游鱼
        SYNERGIES.put(FISH, fishEffects);

        // 🦅 飞禽类：鸟串、辣子鸡
        TagKey<Item> FOWL = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("lunarinispread", "fowl"));
        Map<Integer, MobEffectInstance> fowlEffects = new TreeMap<>(Comparator.reverseOrder());
        fowlEffects.put(2, new MobEffectInstance(ModEffects.FLOW_2_EFFECT, 36000, 0)); // 主味·飞禽
        fowlEffects.put(1, new MobEffectInstance(ModEffects.FLOW_1_EFFECT, 36000, 0)); // 浅尝·飞禽
        SYNERGIES.put(FOWL, fowlEffects);

        // 💛 黄金类：黄金沙拉
        TagKey<Item> GOLDEN = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("lunarinispread", "golden"));
        Map<Integer, MobEffectInstance> goldenEffects = new TreeMap<>(Comparator.reverseOrder());
        goldenEffects.put(1, new MobEffectInstance(ModEffects.GOLDEN_1_EFFECT, 36000, 0)); // 浅尝·黄金
        SYNERGIES.put(GOLDEN, goldenEffects);

        // 👹 魔物类：翻糖蛛眼、粘液饭、烈焰羊排、珍珠咕噜肉
        TagKey<Item> MONSTER = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("lunarinispread", "monster"));
        Map<Integer, MobEffectInstance> monsterEffects = new TreeMap<>(Comparator.reverseOrder());
        monsterEffects.put(2, new MobEffectInstance(ModEffects.MONSTER_2_EFFECT, 36000, 1)); // 主味·魔物
        monsterEffects.put(1, new MobEffectInstance(ModEffects.MONSTER_1_EFFECT, 36000, 0)); // 浅尝·魔物
        SYNERGIES.put(MONSTER, monsterEffects);

        // 🔥 下界类：下界风味刺身、烈焰羊排
        TagKey<Item> NETHER = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("lunarinispread", "nether"));
        Map<Integer, MobEffectInstance> netherEffects = new TreeMap<>(Comparator.reverseOrder());
        netherEffects.put(1, new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 36000, 0)); // 抗火
        SYNERGIES.put(NETHER, netherEffects);

        // ❄️ 冰雪类：寒带风味刺身、凛冬羊排
        TagKey<Item> FROST = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("lunarinispread", "frost"));
        Map<Integer, MobEffectInstance> frostEffects = new TreeMap<>(Comparator.reverseOrder());
        frostEffects.put(1, new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.TUNDRA_STRIDER, 36000, 0)); // 寒带急行
        SYNERGIES.put(FROST, frostEffects);

        // 🌌 末地类：末地风味刺身、紫颂荷包烧、珍珠咕噜肉
        TagKey<Item> ENDER = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("lunarinispread", "ender"));
        Map<Integer, MobEffectInstance> enderEffects = new TreeMap<>(Comparator.reverseOrder());
        enderEffects.put(1, new MobEffectInstance(MobEffects.SLOW_FALLING, 36000, 0)); // 免疫衰落伤害
        SYNERGIES.put(ENDER, enderEffects);

        // 🍰 甜品类：翻糖派、翻糖蛛眼
        TagKey<Item> SWEET = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("lunarinispread", "haste"));
        Map<Integer, MobEffectInstance> sweetEffects = new TreeMap<>(Comparator.reverseOrder());
        sweetEffects.put(2, new MobEffectInstance(ModEffects.SWEET_2_EFFECT, 36000, 0)); // 主味·甜食
        sweetEffects.put(1, new MobEffectInstance(ModEffects.SWEET_1_EFFECT, 36000, 0)); // 浅尝·甜食
        SYNERGIES.put(SWEET, sweetEffects);
    }
}