package net.lunarini.lunarinispread.item.customItem;

import ca.weblite.objc.Client;
import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteBlock;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.lunarini.lunarinispread.api.JsonHelper;
import net.lunarini.lunarinispread.effect.EffectModifier;
import net.lunarini.lunarinispread.util.ModTags;
import net.lunarini.lunarinispread.util.ModTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim; // 用于指定使用动作
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Chopsticks extends Item {

    public static final int MAX_USE_DURATION = 72000;

    public Chopsticks(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();

        if (level.isClientSide()) {
            return InteractionResult.PASS;
        }

        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("lunarinispread", "effects/sweet1.json");
        ResourceManager manager = level.getServer().getResourceManager();
        JsonElement json = JsonHelper.loadJson(manager, id);

        if (json != null && json.isJsonObject()) {
            System.out.println("✅ JSON 加载成功: " + json);

            JsonObject jsonObject = json.getAsJsonObject();
            JsonArray modifiersArray = jsonObject.getAsJsonArray("modifiers");

            if (modifiersArray == null) {
                System.err.println("❌ JSON 中没有找到 'modifiers' 字段");
                return InteractionResult.SUCCESS;
            }

            System.out.println("🔧 modifiers 数组: " + modifiersArray);

            List<EffectModifier> modifiers = modifiersArray.asList().stream()
                    .map(elem -> {
                        var result = EffectModifier.CODEC.parse(JsonOps.INSTANCE, elem);
                        if (result.error().isPresent()) {
                            System.err.println("❌ 解析失败: " + result.error().get().message());
                        }
                        return result.result().orElse(null);
                    })
                    .filter(Objects::nonNull)
                    .toList();

            System.out.println("✅ 解析出 " + modifiers.size() + " 个修饰符: " + modifiers);

        } else {
            System.out.println("❌ JSON 加载失败或不是对象");
        }

        return InteractionResult.SUCCESS;
    }


    private boolean isValidBlock(BlockState blockState) {
        return blockState.is(ModTags.Blocks.SPREAD_ADDITION_BLOCKS);
    }







}
