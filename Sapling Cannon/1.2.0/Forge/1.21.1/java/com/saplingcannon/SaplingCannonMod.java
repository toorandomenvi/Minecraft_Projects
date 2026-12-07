package com.saplingcannon;

import com.saplingcannon.entity.ModEntities;
import com.saplingcannon.item.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SaplingCannonMod.MOD_ID)
public class SaplingCannonMod {
    public static final String MOD_ID = "saplingcannon";

    public SaplingCannonMod(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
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
