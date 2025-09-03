package net.lunarini.lunarinispread.effect;

import net.lunarini.lunarinispread.LunariniSpread;
import net.lunarini.lunarinispread.event.ModEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, "lunarinispread");

    // 自定义效果
    public static final Holder<MobEffect> BEAST_1_EFFECT = MOB_EFFECTS.register("beast_1",
            () -> ModEvents.BEAST_1);
    public static final Holder<MobEffect> BEAST_2_EFFECT = MOB_EFFECTS.register("beast_2",
            () -> new Beast2Effect(MobEffectCategory.NEUTRAL, 0xFF0000));
    public static final Holder<MobEffect> FISH_1_EFFECT = MOB_EFFECTS.register("fish_1",
            () -> new Fish1Effect(MobEffectCategory.NEUTRAL, 0xFF0000));
    public static final Holder<MobEffect> FISH_2_EFFECT = MOB_EFFECTS.register("fish_2",
            () -> new Fish2Effect(MobEffectCategory.NEUTRAL, 0xFF0000));
    public static final Holder<MobEffect> FLOW_1_EFFECT = MOB_EFFECTS.register("flow_1",
            () -> new Flow1Effect(MobEffectCategory.NEUTRAL, 0xFF0000));
    public static final Holder<MobEffect> FLOW_2_EFFECT = MOB_EFFECTS.register("flow_2",
            () -> new Flow2Effect(MobEffectCategory.NEUTRAL, 0xFF0000));
    public static final Holder<MobEffect> GOLDEN_1_EFFECT = MOB_EFFECTS.register("golden_1",
            () -> new Golden1Effect(MobEffectCategory.NEUTRAL, 0xFF0000));
    public static final Holder<MobEffect> MONSTER_1_EFFECT = MOB_EFFECTS.register("monster_1",
            () -> new Monster1Effect(MobEffectCategory.NEUTRAL, 0xFF0000));
    public static final Holder<MobEffect> MONSTER_2_EFFECT = MOB_EFFECTS.register("monster_2",
            () -> new Monster2Effect(MobEffectCategory.NEUTRAL, 0xFF0000));
    public static final Holder<MobEffect> SWEET_1_EFFECT = MOB_EFFECTS.register("sweet_1",
            () -> new Sweet1Effect(MobEffectCategory.NEUTRAL, 0xFF0000));
    public static final Holder<MobEffect> SWEET_2_EFFECT = MOB_EFFECTS.register("sweet_2",
            () -> new Sweet2Effect(MobEffectCategory.NEUTRAL, 0xFF0000));



    // 注册时加入
    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }
}
