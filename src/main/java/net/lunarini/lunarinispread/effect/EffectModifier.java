package net.lunarini.lunarinispread.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

public record EffectModifier(
        ResourceLocation attribute,
        ResourceLocation id,
        Operation operation,  // 改成自定义 Operation
        double amount,
        int duration
) {
    public enum Operation {
        ADDITION("addition"),
        MULTIPLY_BASE("multiply_base"),
        MULTIPLY_TOTAL("multiply_total");

        private final String name;

        Operation(String name) {
            this.name = name;
        }

        public static final Codec<Operation> CODEC = Codec.STRING
                .flatXmap(
                        name -> {
                            for (Operation op : values()) {
                                if (op.name.equals(name)) return DataResult.success(op);
                            }
                            return DataResult.error(() -> "Unknown operation: " + name);
                        },
                        op -> DataResult.success(op.name)
                );
    }

    public static final Codec<EffectModifier> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("attribute").forGetter(EffectModifier::attribute),
            ResourceLocation.CODEC.fieldOf("id").forGetter(EffectModifier::id),
            Operation.CODEC.fieldOf("operation").forGetter(EffectModifier::operation),
            Codec.DOUBLE.fieldOf("amount").forGetter(EffectModifier::amount),
            Codec.INT.fieldOf("duration").forGetter(EffectModifier::duration)
    ).apply(instance, EffectModifier::new));
}