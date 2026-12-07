package com.saplingcannon.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

/** A harmless flying sapling. Plants itself where it lands, or drops as an item if it can't. */
public class SaplingProjectile extends ThrowableItemProjectile {

    /** How far down to look for valid soil when it clips a wall or leaves. */
    private static final int MAX_DROP_SEARCH = 4;

    public SaplingProjectile(EntityType<? extends SaplingProjectile> type, Level level) {
        super(type, level);
    }

    public SaplingProjectile(Level level, LivingEntity shooter) {
        super(ModEntities.SAPLING_PROJECTILE.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.OAK_SAPLING;
    }

    // No onHitEntity damage: hitting a mob or player does nothing except drop the sapling.

    /** Safety net: anything still flying after this long (stuck in an updraft etc.) drops as an item. */
    private static final int MAX_LIFETIME_TICKS = 400;

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && isAlive() && tickCount > MAX_LIFETIME_TICKS) {
            ItemStack drop = getItem().copy();
            if (!drop.isEmpty()) {
                spawnAtLocation(drop);
            }
            discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level().isClientSide) return;

        boolean planted = result.getType() == HitResult.Type.BLOCK && tryPlant((BlockHitResult) result);
        if (!planted) {
            ItemStack drop = getItem().copy();
            if (!drop.isEmpty()) {
                spawnAtLocation(drop);
            }
        }
        discard();
    }

    private boolean tryPlant(BlockHitResult hit) {
        if (!(getItem().getItem() instanceof BlockItem blockItem)) return false;

        Level level = level();
        BlockState sapling = blockItem.getBlock().defaultBlockState();
        BlockPos start = hit.getBlockPos().relative(hit.getDirection());

        for (int i = 0; i <= MAX_DROP_SEARCH; i++) {
            BlockPos pos = start.below(i);
            BlockState existing = level.getBlockState(pos);
            // Stop at anything solid, or water/lava: never plant underwater.
            if (!existing.canBeReplaced() || !existing.getFluidState().isEmpty()) break;
            if (sapling.canSurvive(level, pos)) {
                return place(level, pos, sapling);
            }
        }
        return false;
    }

    private boolean place(Level level, BlockPos pos, BlockState state) {
        Entity placer = getOwner() != null ? getOwner() : this;

        // Fire Forge's place event so claim/protection mods can block it.
        BlockState previous = level.getBlockState(pos);
        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.setBlock(pos, state, Block.UPDATE_ALL)) return false;
        if (EventHooks.onBlockPlace(placer, snapshot, Direction.UP)) {
            level.setBlock(pos, previous, Block.UPDATE_ALL);
            return false;
        }

        SoundType sound = state.getSoundType(level, pos, placer);
        level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS,
                (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        level.gameEvent(placer, GameEvent.BLOCK_PLACE, pos);

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.0);
        }
        return true;
    }
}
