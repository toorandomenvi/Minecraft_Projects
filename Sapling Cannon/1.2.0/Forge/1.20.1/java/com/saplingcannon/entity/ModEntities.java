package com.saplingcannon.entity;

import com.saplingcannon.SaplingCannonMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SaplingCannonMod.MOD_ID);

    public static final RegistryObject<EntityType<SaplingProjectile>> SAPLING_PROJECTILE =
            ENTITIES.register("sapling_projectile", () -> EntityType.Builder
                    .<SaplingProjectile>of(SaplingProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("sapling_projectile"));

    public static final RegistryObject<EntityType<CompostProjectile>> COMPOST_PROJECTILE =
            ENTITIES.register("compost_projectile", () -> EntityType.Builder
                    .<CompostProjectile>of(CompostProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("compost_projectile"));

    private ModEntities() {}
}
