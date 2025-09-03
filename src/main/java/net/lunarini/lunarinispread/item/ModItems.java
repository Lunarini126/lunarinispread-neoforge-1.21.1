package net.lunarini.lunarinispread.item;

import net.lunarini.lunarinispread.LunariniSpread;
import net.lunarini.lunarinispread.item.customItem.Chopsticks;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(LunariniSpread.MOD_ID);

    public static final DeferredItem<Item> CHOPSTICKS =
            ITEMS.register("chopsticks", () -> new Chopsticks(new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
