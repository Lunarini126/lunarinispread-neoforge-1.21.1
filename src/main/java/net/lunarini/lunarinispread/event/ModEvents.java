package net.lunarini.lunarinispread.event;

import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteBlock;
import net.lunarini.lunarinispread.api.EffectModifierManager;
import net.lunarini.lunarinispread.attribute.ModAttributes;
import net.lunarini.lunarinispread.effect.Beast1Effect;
import net.lunarini.lunarinispread.util.ModTools;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

import java.util.List;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
public class ModEvents {
    @SubscribeEvent
    public static void addAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, ModAttributes.COOKING_SKILL);
    }

    @SubscribeEvent
    public static void onEntityMount(EntityMountEvent event) {
        Entity mounting = event.getEntityMounting();     // 正在上/下坐骑的实体
        Entity mounted = event.getEntityBeingMounted(); // 被骑乘的实体
        boolean isDismounting = event.isDismounting();  // 是下坐骑？

        // 只关心玩家
        if (mounting instanceof Player player) {
            if (isDismounting) {
                ModTools.digestion(player);
            }
        }
    }

    @SubscribeEvent
    public static void onBlockDestroy(BlockEvent.BreakEvent event){
        ModTools.destroyFoodBiteBlock(event.getState(), event.getPlayer().level(), event.getPos());
    }

    //在工具提示中显示食物新鲜度
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();
        if (player == null) {
            return;
        }
        Level level = event.getEntity().level();
        if (stack.getItem() instanceof BlockItem blockItem) { // 限制特定物品
            Block block = blockItem.getBlock();
            if (block instanceof FoodBiteBlock){
                long productionDate = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                        .copyTag().getLong( "production_date");
                long a = (level.getGameTime() - productionDate)/12000;
                int freshness = 5 - (int)Math.min(a,10);
                List<Component> tooltip = event.getToolTip();
                String key = "tooltip.lunarinispread.freshness";
                MutableComponent message = Component.translatable(key, freshness).withStyle(ChatFormatting.GRAY);
                tooltip.add(message);
            }
        }
    }


    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        Player player = event.getEntity();
        InteractionHand hand = event.getHand();

        if (level.isClientSide) {
            return;
        }

        BlockState state = level.getBlockState(pos);

        if (!(state.getBlock() instanceof FoodBiteBlock foodBiteBlock)) {
            return;
        }
        event.setCanceled(true);


        // 检查玩家是否在载具上（你的自定义规则）
        if (!player.isPassenger()) {
            ModTools.sendActionBarMessage(player, "should_not_eat_on_ground");
            return;
        }

        // 获取所有相连的 FoodBiteBlock
        List<BlockPos> connected = ModTools.connectFoodBiteBlock(level, pos, 10);
        if (connected == null || connected.isEmpty()) {
            return;
        }

        boolean anyAte = false;

        // ✅ 遍历所有相连方块，调用 useWithoutItem
        for (BlockPos p : connected) {
            BlockState otherState = level.getBlockState(p);

            // 确保是 FoodBiteBlock 类型
            if (!(otherState.getBlock() instanceof FoodBiteBlock otherBlock)) {
                continue;
            }

            // 构造模拟的 BlockHitResult
            Vec3 hitVec = new Vec3(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5);
            BlockHitResult fakeHit = new BlockHitResult(hitVec, event.getFace(), p, false);

            // ✅ 调用 useWithoutItem 方法
            InteractionResult result = otherBlock.useWithoutItem(otherState, level, p, player, fakeHit);

            if (result.consumesAction()) { // SUCCESS 或 CONSUME 都算成功
                anyAte = true;
            }
        }
    }

    //加载json
    public static final MobEffect BEAST_1 = new Beast1Effect();
    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        MinecraftServer server = event.getServer();

        // ✅ 现在 server 不为 null，可以安全加载
        EffectModifierManager.loadModifiers(server, BEAST_1, "beast1");

        // 其他效果...
        // EffectModifierManager.loadModifiers(server, OTHER_EFFECT, "other_effect");
    }
}
