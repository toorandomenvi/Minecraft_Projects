package com.saplingcannon.client;

import com.saplingcannon.SaplingCannonMod;
import com.saplingcannon.entity.ModEntities;
import com.saplingcannon.item.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Client-only half of the mod: projectile rendering and the two-handed cannon pose. */
@Mod(value = SaplingCannonMod.MOD_ID, dist = Dist.CLIENT)
public class SaplingCannonClient {

    public SaplingCannonClient(IEventBus modBus) {
        modBus.addListener(SaplingCannonClient::registerRenderers);
        modBus.addListener(SaplingCannonClient::registerClientExtensions);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SAPLING_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.COMPOST_PROJECTILE.get(), ThrownItemRenderer::new);
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        // Hold both cannons out in front with both hands, like a crossbow.
        event.registerItem(new IClientItemExtensions() {
            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }
        }, ModItems.SAPLING_CANNON.get(), ModItems.COMPOST_CANNON.get());
    }
}
