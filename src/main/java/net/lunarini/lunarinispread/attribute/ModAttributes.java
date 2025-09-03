package net.lunarini.lunarinispread.attribute;



import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, "lunarinispread");

    // 注册 cooking_skill 属性
    public static final DeferredHolder<Attribute, Attribute> COOKING_SKILL =
            ATTRIBUTES.register("cooking_skill", () ->
                    new RangedAttribute("attribute.lunarinispread.cooking_skill",
                            5, 0, 20).setSyncable(true));

}