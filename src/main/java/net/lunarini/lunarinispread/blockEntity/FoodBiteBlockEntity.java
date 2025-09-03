package net.lunarini.lunarinispread.blockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FoodBiteBlockEntity extends BlockEntity {



    public FoodBiteBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOOD_BITE_BLOCK_ENTITY.get(), pos, state);
    }



    //此处定义了实体的nbt，但是由于无法在物品和方块实体之间同步，暂时废除，使用会自动在服务器同步的custom NBT
//    private int freshness;
//    private int quality;
//    @Override
//    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
//        super.loadAdditional(tag, registries);
//        this.freshness = tag.getInt("freshness");
//        this.quality = tag.getInt("quality");
//    }
//    @Override
//    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
//        super.saveAdditional(tag, registries);
//        tag.putInt("freshness", this.freshness);
//        tag.putInt("quality", this.quality);
//    }
//
//    public int getFreshness() {
//        return this.freshness;
//    }
//
//    public int getQuality() {
//        return this.quality;
//    }
//
//    public void setFreshness(int freshness) {
//        this.freshness = freshness;
//        this.setChanged();
//    }
//
//    public void setQuality(int quality) {
//        this.quality = quality;
//        this.setChanged();
//    }
}
