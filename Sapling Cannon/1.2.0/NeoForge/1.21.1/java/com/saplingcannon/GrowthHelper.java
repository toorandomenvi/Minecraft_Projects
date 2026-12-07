package com.saplingcannon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import org.jetbrains.annotations.Nullable;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Shared growth logic for the Compost item and the Compost projectile's splash. */
public final class GrowthHelper {

    /** How many times to retry a tree that fails to generate (e.g. random height didn't fit). */
    private static final int MAX_GROW_ATTEMPTS = 3;
    /**
     * After a sapling fails to grow (no room, lone dark oak...), skip it for this many ticks.
     * Several overlapping compost splashes would otherwise retry the same expensive tree placement.
     */
    private static final long FAILED_RETRY_COOLDOWN = 100;
    /** Per-world memory of recent failures. Weak keys, so unloaded worlds are freed automatically. */
    private static final Map<ServerLevel, Long2LongOpenHashMap> RECENT_FAILURES = new WeakHashMap<>();
    /** Particle + sound event vanilla uses for bone meal. */
    public static final int BONEMEAL_EFFECT = 1505;

    private GrowthHelper() {}

    public static boolean isSapling(BlockState state) {
        return state.is(BlockTags.SAPLINGS) && state.getBlock() instanceof BonemealableBlock;
    }

    /**
     * Grows a sapling into a tree right now, skipping the usual random chance.
     * Still fails if there's no room for the tree, or for 2x2-only trees (dark oak) planted alone.
     */
    public static boolean forceGrowSapling(ServerLevel level, BlockPos pos, @Nullable Player actor) {
        BlockState state = level.getBlockState(pos);
        if (!isSapling(state)) return false;
        // Hanging mangrove propagules should not sprout a tree mid-air.
        if (state.hasProperty(BlockStateProperties.HANGING) && state.getValue(BlockStateProperties.HANGING)) return false;
        if (recentlyFailed(level, pos)) return false;

        // Let protection/claim mods veto it, exactly like real bone meal.
        BonemealEvent event = EventHooks.fireBonemealEvent(actor, level, pos, state, new ItemStack(Items.BONE_MEAL));
        if (event.isCanceled()) return event.isSuccessful();

        Block saplingBlock = state.getBlock();
        BonemealableBlock bonemealable = (BonemealableBlock) saplingBlock;
        for (int attempt = 0; attempt < MAX_GROW_ATTEMPTS; attempt++) {
            BlockState current = level.getBlockState(pos);
            if (!current.is(saplingBlock)) return true; // it grew
            if (current.hasProperty(SaplingBlock.STAGE) && current.getValue(SaplingBlock.STAGE) == 0) {
                current = current.setValue(SaplingBlock.STAGE, 1); // skip the "half grown" step
                level.setBlock(pos, current, Block.UPDATE_NONE);
            }
            bonemealable.performBonemeal(level, level.random, pos, current);
        }
        boolean grown = !level.getBlockState(pos).is(saplingBlock);
        if (!grown) rememberFailure(level, pos);
        return grown;
    }

    private static boolean recentlyFailed(ServerLevel level, BlockPos pos) {
        Long2LongOpenHashMap failures = RECENT_FAILURES.get(level);
        if (failures == null) return false;
        long key = pos.asLong();
        return failures.containsKey(key) && level.getGameTime() - failures.get(key) < FAILED_RETRY_COOLDOWN;
    }

    private static void rememberFailure(ServerLevel level, BlockPos pos) {
        Long2LongOpenHashMap failures = RECENT_FAILURES.computeIfAbsent(level, l -> new Long2LongOpenHashMap());
        long now = level.getGameTime();
        if (failures.size() > 256) {
            // Prune old entries so the map can never grow without bound.
            failures.long2LongEntrySet().removeIf(e -> now - e.getLongValue() >= FAILED_RETRY_COOLDOWN);
        }
        failures.put(pos.asLong(), now);
    }

    /** One normal bone meal application on a crop. */
    public static boolean bonemealCrop(ServerLevel level, BlockPos pos, @Nullable Player actor) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BonemealableBlock crop)) return false;
        if (!crop.isValidBonemealTarget(level, pos, state)) return false;
        BonemealEvent event = EventHooks.fireBonemealEvent(actor, level, pos, state, new ItemStack(Items.BONE_MEAL));
        if (event.isCanceled()) return event.isSuccessful();
        crop.performBonemeal(level, level.random, pos, state);
        return true;
    }

    /** Grows every sapling (and optionally crop) within a circle around the centre. */
    public static void splash(ServerLevel level, BlockPos center, int radius, boolean includeCrops, @Nullable Player actor) {
        List<BlockPos> saplings = new ArrayList<>();
        List<BlockPos> crops = new ArrayList<>();
        int r2 = radius * radius;

        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -2, -radius), center.offset(radius, 3, radius))) {
            int dx = p.getX() - center.getX();
            int dz = p.getZ() - center.getZ();
            if (dx * dx + dz * dz > r2) continue;
            // Never force-load a chunk just to look at it (splashes near the edge of loaded terrain).
            if (!level.isLoaded(p)) continue;
            BlockState s = level.getBlockState(p);
            if (isSapling(s)) {
                saplings.add(p.immutable());
            } else if (includeCrops && s.is(BlockTags.CROPS)) {
                crops.add(p.immutable());
            }
        }

        for (BlockPos p : saplings) {
            if (forceGrowSapling(level, p, actor)) {
                level.levelEvent(BONEMEAL_EFFECT, p, 15);
            }
        }
        for (BlockPos p : crops) {
            if (bonemealCrop(level, p, actor)) {
                level.levelEvent(BONEMEAL_EFFECT, p, 15);
            }
        }
    }
}
