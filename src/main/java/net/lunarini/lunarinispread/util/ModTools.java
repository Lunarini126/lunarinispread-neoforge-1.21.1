package net.lunarini.lunarinispread.util;

import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.google.common.io.CharStreams;
import com.google.gson.Gson;
import net.lunarini.lunarinispread.blockEntity.FoodBiteBlockEntity;
import net.lunarini.lunarinispread.foodSynergy.FoodSynergy;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

public class ModTools {
    public static int getQuality (Level level, ItemStack stack, double cookingSkill){
        RandomSource random = RandomSource.create();
        double baseMean = cookingSkill * 0.19;
        double variance = 0.35;
        double rawQuality = baseMean + random.nextGaussian() * Math.sqrt(variance);
        return Mth.clamp((int)Math.round(rawQuality), 0, 5);
    }

    public static void applyQualityName(ItemStack stack,int quality){
        String key = "quality.suffix." + quality;
        Component suffix = Component.translatable(key);
        Component originalName = stack.getDisplayName();
        String originalText = originalName.getString();
        if (originalText.startsWith("[") && originalText.endsWith("]")) {
            originalText = originalText.substring(1, originalText.length() - 1);
        }
        originalName = Component.literal(originalText);
        Component newName = Component.literal("").append(originalName).append(suffix);
        stack.set(DataComponents.CUSTOM_NAME, newName.copy().setStyle(Style.EMPTY.withItalic(false)));
    }

    public static Boolean recordEatFood(Player player, BlockEntity blockEntity, long productionDate, int quality, int maxBites) {
        BlockState state = blockEntity.getBlockState();
        CompoundTag persistentData = player.getPersistentData();

        // === 1. 更新胃容量 ===
        if (!persistentData.contains("lunarinispread:stomach", CompoundTag.TAG_COMPOUND)) {
            persistentData.put("lunarinispread:stomach", new CompoundTag());
        }
        CompoundTag stomach = persistentData.getCompound("lunarinispread:stomach");
        int bites = stomach.getInt("bites");
        int bitesToAdd = 60 / maxBites;
        int bitesResult = bites + bitesToAdd;

        if (bitesResult > 360) {
            return false;
        }
        stomach.putInt("bites", bitesResult);

        // === 2. 记录这个食物被吃下了（添加到列表）===
        ListTag eatenList = stomach.getList("lunarinispread:eaten_food_list", Tag.TAG_STRING);
        String foodId = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();

        boolean alreadyEaten = false;
        for (int i = 0; i < eatenList.size(); i++) {
            if (eatenList.getString(i).equals(foodId)) {
                alreadyEaten = true;
                break;
            }
        }
        if (!alreadyEaten) {
            eatenList.add(StringTag.valueOf(foodId));
        }
        stomach.put("lunarinispread:eaten_food_list", eatenList);

        // === 3. 保存食物属性（支持累加 bitesAdded）===
        CompoundTag food;
        if (stomach.contains(foodId, CompoundTag.TAG_COMPOUND)) {
            // 👉 如果之前吃过，读出旧数据
            food = stomach.getCompound(foodId);
            int previousBites = food.getInt("bitesAdded");
            food.putInt("bitesAdded", previousBites + bitesToAdd); // 累加
        } else {
            // 👉 第一次吃，新建
            food = new CompoundTag();
            food.putLong("production_date", productionDate);
            food.putInt("quality", quality);
            food.putInt("bitesAdded", bitesToAdd);
        }

        // 保留最低品质
        food.putInt("quality", Math.min(food.getInt("quality"), quality));
        food.putLong("production_date", Math.min(food.getLong("production_date"), productionDate));

        stomach.put(foodId, food);

        return true;
    }

    public static void digestion(Player player){
        double quality = 0;
        double foodCount = 0;
        double freshness = 0;
        double eachFreshness = 0;
        int score = 0;

        CompoundTag persistentData = player.getPersistentData();
        CompoundTag stomach = persistentData.getCompound("lunarinispread:stomach");
        // 获取吃过的食物列表
        ListTag eatenList = stomach.getList("lunarinispread:eaten_food_list", Tag.TAG_STRING);
        if (eatenList.isEmpty()) {
            return; // 没吃过东西
        }

        // ✅ 1. 统计吃了哪些类别的食物（用于组合羁绊）
        Set<TagKey<Item>> eatenTags = new HashSet<>();

        // ✅ 2. 统计每个类别吃了多少次（用于累计羁绊）
        Map<TagKey<Item>, Integer> tagCount = new HashMap<>();

        // 🔁 遍历每一个被吃下的食物
        for (int i = 0; i < eatenList.size(); i++) {
            String foodId = eatenList.getString(i);

            // 检查这个食物的 NBT 是否存在
            if (!stomach.contains(foodId, CompoundTag.TAG_COMPOUND)) {
                continue;
            }


            CompoundTag foodData = stomach.getCompound(foodId);
            int bitesAdded = foodData.getInt("bitesAdded");
            if (bitesAdded < 60)
                continue;

            long a = (player.level().getGameTime() - foodData.getLong("production_date"))/12000;
            a = Math.min(a,10);
            System.out.println("a:"+a);
            eachFreshness = 5-a;
            freshness += (int)eachFreshness;
            quality += foodData.getInt("quality");
            foodCount += 1;


            // ✅ 在这里处理每一个食物
//            player.sendSystemMessage(Component.literal("消化: " + foodId));
//            player.sendSystemMessage(Component.literal("食量: " + bitesAdded));
//            player.sendSystemMessage(Component.literal("新鲜度: " + freshness));
//            player.sendSystemMessage(Component.literal("品质: " + quality));

            // 🔍 转换为 Item 并检查 Tag
            ResourceLocation itemId = ResourceLocation.tryParse(foodId);
            if (itemId == null) continue;

            Item item = BuiltInRegistries.ITEM.get(itemId);
            if (item == Items.AIR) continue;
            ItemStack stack = new ItemStack(item);

            // ✅ 遍历所有羁绊类别，检查这个食物属于哪些 Tag
            for (Map.Entry<TagKey<Item>, Map<Integer, MobEffectInstance>> entry : FoodSynergy.SYNERGIES.entrySet()) {
                TagKey<Item> tag = entry.getKey();
                if (stack.is(tag)) {
                    eatenTags.add(tag);                    // 记录：吃了这个类别
                    tagCount.merge(tag, 1, Integer::sum);  // 记录：这个类别 +1 次
                }
            }
        }
        quality = Math.round(quality / foodCount);
        freshness = Math.round(freshness / foodCount);
        score = (int)quality + (int)freshness - 4;
        if (score < 0){
            if (foodCount < 1){
                ModTools.sendSystemMessage(player,"not_full");
                return;
            }
            ModTools.sendSystemMessage(player,"these_dishes_taste_awful");
            player.addEffect(new MobEffectInstance(
                    MobEffects.BLINDNESS,
                    60,
                    0,
                    false,
                    false
            ));
            persistentData.remove("lunarinispread:stomach");
            return;
        }
        // ✅ 3. 触发羁绊效果
        for (Map.Entry<TagKey<Item>, Map<Integer, MobEffectInstance>> entry : FoodSynergy.SYNERGIES.entrySet()) {
            TagKey<Item> tag = entry.getKey();
            Map<Integer, MobEffectInstance> effects = entry.getValue(); // 已按降序排列
            int count = tagCount.getOrDefault(tag, 0);

            // ✅ 从高到低，找到第一个满足的就触发
            for (Map.Entry<Integer, MobEffectInstance> effectEntry : effects.entrySet()) {
                int threshold = effectEntry.getKey();
                if (count >= threshold) {
                    MobEffectInstance effect = effectEntry.getValue();
                    player.addEffect(new MobEffectInstance(
                            effect.getEffect(),
                            effect.getDuration(),
                            effect.getAmplifier() + score,
                            false,
                            false
                    ));
                    break; // ✅ 找到最高等级后立即退出，不再触发低等级
                }
            }
        }
        switch (score){
            case 4:
                ModTools.sendSystemMessage(player,"these_dishes_are_ok");
                break;
            case 5:
                ModTools.sendSystemMessage(player,"these_dishes_are_good");
                break;
            case 6:
                ModTools.sendSystemMessage(player,"these_dishes_are_great");
                break;
         }

        persistentData.remove("lunarinispread:stomach");
    }


    //以下几个获取可翻译文本组件和发送信息的方法模仿森罗物语
    public static void sendActionBarMessage(LivingEntity user, String type) {
        if (user instanceof ServerPlayer serverPlayer) {
            String key = "tip.lunarinispread." + type;
            MutableComponent message = Component.translatable(key);
            serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(message));
        }
    }

    public static void sendSystemMessage(Player player, String type) {
            String key = "tip.lunarinispread." + type;
            MutableComponent message = Component.translatable(key);
            player.sendSystemMessage(message);
    }

    public static void destroyFoodBiteBlock(BlockState state, Level level, BlockPos pos){
        if (!(state.getBlock() instanceof FoodBiteBlock foodBiteBlock))
            return;
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null||level.isClientSide)
            return;

        CompoundTag persistentData = blockEntity.saveWithFullMetadata(level.registryAccess());
        CompoundTag components = persistentData.getCompound("components");
        CompoundTag customData = components.getCompound("minecraft:custom_data");
        int bites = state.getValue(foodBiteBlock.getBites());
        if (bites != 0)
            return;

        int quality = customData.getInt("quality");
        long productionDate = customData.getLong("production_date");
        System.out.println("quality: " + quality);
        System.out.println("production_date: " + productionDate);
        ItemStack itemStack = new ItemStack(state.getBlock().asItem());
        CustomData.update(DataComponents.CUSTOM_DATA, itemStack, tag -> tag.putInt("quality", quality));
        CustomData.update(DataComponents.CUSTOM_DATA, itemStack, tag -> tag.putLong("production_date",productionDate));
        ModTools.applyQualityName(itemStack, quality);
        ItemEntity itemEntity = new ItemEntity(
                level,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                itemStack
        );
        itemEntity.setDeltaMovement(new Vec3(0, 0.1, 0));
        level.addFreshEntity(itemEntity);
        level.destroyBlock(pos, false);
    }

    public static List<BlockPos> connectFoodBiteBlock(Level level, BlockPos pos, int maxBlocks) {
        if (!level.isLoaded(pos)) return null;

        BlockState startState = level.getBlockState(pos);
        Block targetBlock = startState.getBlock();

        if (targetBlock == Blocks.AIR) return null; // 防止空气块扩散

        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        List<BlockPos> connected = new ArrayList<>(); // 保存所有找到的方块

        queue.add(pos);
        visited.add(pos);

        while (!queue.isEmpty() && connected.size() < maxBlocks) {
            BlockPos current = queue.poll();
            connected.add(current); // 添加到结果列表

            // 检查六个方向
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = current.relative(direction);

                // 跳过已访问或超出范围
                if (!level.isLoaded(neighbor) || visited.contains(neighbor)) continue;

                BlockState state = level.getBlockState(neighbor);
                if (state.getBlock() instanceof FoodBiteBlock) { //判断类型
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        List<BlockPos> connected_1 = new ArrayList<>();

        // 🔁 你可以在这里写任何你想要的条件！
        // 示例 1：只保留 Y 坐标 >= 起始位置 Y 的方块（只向上吃）
        for (BlockPos p : connected) {
            BlockState state = level.getBlockState(p);
            FoodBiteBlock foodBiteBlock = (FoodBiteBlock)state.getBlock();
            int maxBites = foodBiteBlock.getMaxBites();
            int bites = state.getValue(foodBiteBlock.getBites());
            if (bites < maxBites) {
                connected_1.add(p);
            }
        }
        List<BlockPos> randomThree = new ArrayList<>();
        if (!connected_1.isEmpty()) {
            // 打乱列表顺序
            Collections.shuffle(connected_1, new Random());

            // 取前 3 个（或更少，如果不足 3 个）
            int count = Math.min(3, connected_1.size());

            for (int i = 0; i < count; i++) {
                randomThree.add(connected_1.get(i));
            }
        }
        return randomThree;
    }
}
