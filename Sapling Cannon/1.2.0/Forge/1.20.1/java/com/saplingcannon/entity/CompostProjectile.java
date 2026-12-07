package com.saplingcannon.entity;

import com.saplingcannon.GrowthHelper;
import com.saplingcannon.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.util.FakePlayerFactory;

/** A harmless lump of compost. On landing it splashes, growing everything nearby. */
public class CompostProjectile extends ThrowableItemProjectile {

    /** Splash radius in blocks. */
    public static final int SPLASH_RADIUS = 5;
    /** Also bone-meal crops (wheat, carrots, etc.) inside the splash. */
    public static final boolean SPLASH_CROPS = true;

    public CompostProjectile(EntityType<? extends CompostProjectile> type, Level level) {
        super(type, level);
    }

    public CompostProjectile(Level level, LivingEntity shooter) {
        super(ModEntities.COMPOST_PROJECTILE.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.COMPOST.get();
    }

    /** Safety net: anything still flying after this long (stuck in an updraft etc.) is removed. */
    private static final int MAX_LIFETIME_TICKS = 400;

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && isAlive() && tickCount > MAX_LIFETIME_TICKS) {
            discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel level)) return;

        Player actor = getOwner() instanceof Player p ? p : FakePlayerFactory.getMinecraft(level);
        BlockPos center = result instanceof BlockHitResult bhr
                ? bhr.getBlockPos()
                : BlockPos.containing(result.getLocation()).below();

        // 1. Splash: every sapling in range grows into a tree, crops get a dose of bone meal.
        GrowthHelper.splash(level, center, SPLASH_RADIUS, SPLASH_CROPS, actor);

        // 2. Where it actually landed, act like normal bone meal (grass sprouts grass and flowers).
        if (result instanceof BlockHitResult && !GrowthHelper.isSapling(level.getBlockState(center))) {
            if (BoneMealItem.applyBonemeal(new ItemStack(Items.BONE_MEAL), level, center, actor)) {
                level.levelEvent(GrowthHelper.BONEMEAL_EFFECT, center, 15);
            }
        }

        // Splat effects
        double x = getX(), y = getY(), z = getZ();
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, getItem()), x, y, z,
                12, 0.3, 0.2, 0.3, 0.12);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 0.3, z,
                15, SPLASH_RADIUS * 0.5, 0.3, SPLASH_RADIUS * 0.5, 0.0);
        level.playSound(null, x, y, z, SoundEvents.COMPOSTER_FILL_SUCCESS, SoundSource.BLOCKS, 1.0F, 1.0F);

        discard();
    }
}
