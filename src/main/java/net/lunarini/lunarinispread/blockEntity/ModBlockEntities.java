package net.lunarini.lunarinispread.blockEntity;

import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.lunarini.lunarinispread.LunariniSpread;

import java.util.ArrayList;
import java.util.function.Supplier;

public class ModBlockEntities {

    // 1. 创建 DeferredRegister
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, LunariniSpread.MOD_ID);

    // 2. 注册你的 BlockEntityType
    public static final Supplier<BlockEntityType<FoodBiteBlockEntity>> FOOD_BITE_BLOCK_ENTITY = BLOCK_ENTITIES.register(
            "food_bite_block_entity",
            () -> BlockEntityType.Builder.of(
                            FoodBiteBlockEntity::new,
                            getAllFoodBiteBlocks() // 动态获取所有 FoodBiteBlock
                    )
                    .build(null)
    );

    // 3. 扫描所有 FoodBiteBlock 类型的方块
    private static Block[] getAllFoodBiteBlocks() {
        var blocks = new ArrayList<Block>();
        // 遍历所有注册的方块
        for (var block : BuiltInRegistries.BLOCK) {
            if (block instanceof FoodBiteBlock) {
                blocks.add(block);
            }
        }
        return blocks.toArray(new Block[0]);
    }

    // 4. 注册方法（在 mod 构造函数中调用）
    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}