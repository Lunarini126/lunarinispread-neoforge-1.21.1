package net.lunarini.lunarinispread.mixin;

import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBlock;
import net.lunarini.lunarinispread.attribute.ModAttributes;
import net.lunarini.lunarinispread.blockEntity.FoodBiteBlockEntity;
import net.lunarini.lunarinispread.util.ModTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Mixin(FoodBiteBlock.class)
public abstract class FoodBiteBlockMixin extends FoodBlock implements EntityBlock {
    @Shadow @Final private IntegerProperty bites;

    @Shadow @Final private int maxBites;

    @Shadow public abstract int getMaxBites();

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FoodBiteBlockEntity(pos, state);
    }

    /**
     * @author Lunarini
     * @reason 覆盖原方法，使用新的食用逻辑
     */
    @Overwrite @NotNull
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit)
    {
        FoodBiteBlockEntity blockEntity = (FoodBiteBlockEntity) level.getBlockEntity(pos);
        if (level.isClientSide||blockEntity == null)
            return InteractionResult.SUCCESS;

        if (!player.isPassenger()) {
            ModTools.sendActionBarMessage(player, "should_not_eat_on_ground");
            return InteractionResult.SUCCESS;
        }
        int bites = (Integer)state.getValue(this.bites);
        int maxBites = this.getMaxBites();
        CompoundTag nbt = blockEntity.saveWithFullMetadata(level.registryAccess());
        CompoundTag nbt1 = nbt.getCompound("components");
        CompoundTag nbt2 = nbt1.getCompound("minecraft:custom_data");


        long productionDate = nbt2.getLong("production_date");
        int quality = nbt2.getInt("quality");

        if (bites >= maxBites)
            return InteractionResult.SUCCESS;

        Boolean result = ModTools.recordEatFood(player,blockEntity,productionDate,quality,maxBites);
        if (!result){
            ModTools.sendActionBarMessage(player, "cannot_eat_anymore");
            return InteractionResult.SUCCESS;
        }
        level.setBlock(pos, (BlockState)state.setValue(this.bites, bites + 1), 3);
        return InteractionResult.SUCCESS;
    }
}
