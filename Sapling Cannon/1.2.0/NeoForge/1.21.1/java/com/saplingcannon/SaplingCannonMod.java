package com.saplingcannon;

import com.saplingcannon.entity.ModEntities;
import com.saplingcannon.item.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(SaplingCannonMod.MOD_ID)
public class SaplingCannonMod {
    public static final String MOD_ID = "saplingcannon";

    public SaplingCannonMod(IEventBus modBus) {
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        modBus.addListener(this::addToCreativeTabs);
    }

    private void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.SAPLING_CANNON);
            event.accept(ModItems.COMPOST_CANNON);
            event.accept(ModItems.COMPOST);
        }
    }
}
