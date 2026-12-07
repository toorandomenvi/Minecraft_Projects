package com.saplingcannon.item;

import com.saplingcannon.SaplingCannonMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SaplingCannonMod.MOD_ID);

    public static final RegistryObject<Item> SAPLING_CANNON = ITEMS.register("sapling_cannon",
            () -> new SaplingCannonItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> COMPOST_CANNON = ITEMS.register("compost_cannon",
            () -> new CompostCannonItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> COMPOST = ITEMS.register("compost",
            () -> new CompostItem(new Item.Properties()));

    private ModItems() {}
}
