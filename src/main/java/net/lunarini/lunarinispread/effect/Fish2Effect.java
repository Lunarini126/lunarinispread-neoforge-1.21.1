package net.lunarini.lunarinispread.effect;

import net.lunarini.lunarinispread.LunariniSpread;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class Fish2Effect extends MobEffect {

    // 唯一 ID（推荐用 modid + effect + attr）
    private static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(LunariniSpread.MOD_ID, "fish_1");

    private static final ResourceLocation EFFECT_ID_2 =
            ResourceLocation.fromNamespaceAndPath(LunariniSpread.MOD_ID, "fish_2");

    public Fish2Effect(MobEffectCategory category, int color) {
        super(category, color);

        // ✅ 在构造时添加攻击力加成！
        this.addAttributeModifier(
                Attributes.OXYGEN_BONUS,
                EFFECT_ID,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                level -> 0.10 + 0.02 * level
        ).addAttributeModifier(
                Attributes.WATER_MOVEMENT_EFFICIENCY,
                EFFECT_ID_2,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                level -> 0.10 + 0.02 * level
        );
    }




}
