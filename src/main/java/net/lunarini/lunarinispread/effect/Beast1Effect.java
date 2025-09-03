package net.lunarini.lunarinispread.effect;

import net.lunarini.lunarinispread.LunariniSpread;
import net.lunarini.lunarinispread.api.EffectModifierManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class Beast1Effect extends MobEffect {

    public Beast1Effect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF55FF);
    }
}
