package com.saplingcannon.entity;

import com.saplingcannon.SaplingCannonMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, SaplingCannonMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SaplingProjectile>> SAPLING_PROJECTILE =
            ENTITIES.register("sapling_projectile", () -> EntityType.Builder
                    .<SaplingProjectile>of(SaplingProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("sapling_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<CompostProjectile>> COMPOST_PROJECTILE =
            ENTITIES.register("compost_projectile", () -> EntityType.Builder
                    .<CompostProjectile>of(CompostProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("compost_projectile"));

    private ModEntities() {}
}
