package com.saplingcannon.item;

import com.saplingcannon.SaplingCannonMod;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SaplingCannonMod.MOD_ID);

    public static final DeferredItem<Item> SAPLING_CANNON = ITEMS.register("sapling_cannon",
            () -> new SaplingCannonItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> COMPOST_CANNON = ITEMS.register("compost_cannon",
            () -> new CompostCannonItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> COMPOST = ITEMS.register("compost",
            () -> new CompostItem(new Item.Properties()));

    private ModItems() {}
}
