package net.lunarini.lunarinispread.mixin;

import com.github.ysbbbbbb.kaleidoscopecookery.advancements.critereon.ModEventTrigger;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.PotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModTrigger;
import com.github.ysbbbbbb.kaleidoscopecookery.item.BowlFoodBlockItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.BowlFoodOnlyItem;
import com.github.ysbbbbbb.kaleidoscopecookery.util.ItemUtils;
import net.lunarini.lunarinispread.attribute.ModAttributes;
import net.lunarini.lunarinispread.util.ModTools;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotBlockEntity.class)
public class PotBlockEntityMixin {
    @Inject(method = "takeOutWithCarrier", at = @At("RETURN"))
    private void takeOutWithCarrier(Level level, LivingEntity user, ItemStack mainHandItem, ItemStack finallyResult, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            if (!(finallyResult.getItem() instanceof BowlFoodBlockItem))
                return;
            if (!finallyResult.isEmpty()) {
                AttributeInstance attribute = user.getAttribute(ModAttributes.COOKING_SKILL);
                if (attribute == null) {
                    return;
                }
                double cookingSkill = attribute.getValue();
                int quality = ModTools.getQuality(level, finallyResult, cookingSkill);
                long productionDate = level.getGameTime();
                CustomData.update(DataComponents.CUSTOM_DATA, finallyResult, tag -> tag.putInt("quality",quality));
                CustomData.update(DataComponents.CUSTOM_DATA, finallyResult, tag -> tag.putLong("production_date",productionDate));
                ModTools.applyQualityName(finallyResult, quality);
            }
        }
    }
}