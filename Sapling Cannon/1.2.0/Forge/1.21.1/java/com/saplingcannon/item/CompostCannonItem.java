package com.saplingcannon.item;

import com.saplingcannon.entity.CompostProjectile;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CompostCannonItem extends Item {

    // ---- Tuning knobs ----
    /** Compost launched per shot. Each one splashes its own area, so a lower number still covers a lot. */
    public static final int COMPOST_PER_SHOT = 8;
    /** Ticks between shots (20 ticks = 1 second). */
    public static final int COOLDOWN_TICKS = 20;
    /** Launch speed (snowball = 1.5). */
    public static final float LAUNCH_VELOCITY = 1.4F;
    /** Shotgun scatter. Copy your Sapling Cannon's SPREAD value here to match it. */
    public static final float SPREAD = 30.0F;

    public CompostCannonItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack cannon = player.getItemInHand(hand);
        boolean creative = player.getAbilities().instabuild;

        List<ItemStack> ammo = findAmmo(player);
        if (ammo.isEmpty()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.saplingcannon.no_compost"), true);
            }
            return InteractionResultHolder.fail(cannon);
        }

        ItemStack gunpowder = findGunpowder(player);
        if (!creative && gunpowder.isEmpty()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.saplingcannon.no_gunpowder"), true);
            }
            return InteractionResultHolder.fail(cannon);
        }

        if (!level.isClientSide) {
            if (!creative) {
                gunpowder.shrink(1);
            }

            int fired = 0;
            for (ItemStack source : ammo) {
                while (fired < COMPOST_PER_SHOT && !source.isEmpty()) {
                    CompostProjectile projectile = new CompostProjectile(level, player);
                    projectile.setItem(source.copyWithCount(1));
                    projectile.shootFromRotation(player, player.getXRot(), player.getYRot(),
                            0.0F, LAUNCH_VELOCITY, SPREAD);
                    level.addFreshEntity(projectile);
                    if (!creative) {
                        source.shrink(1);
                    }
                    fired++;
                }
                if (fired >= COMPOST_PER_SHOT) break;
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0F, 0.6F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.COMPOSTER_FILL, SoundSource.PLAYERS, 1.0F, 0.8F);

            if (level instanceof ServerLevel serverLevel) {
                Vec3 muzzle = player.getEyePosition().add(player.getLookAngle().scale(1.2));
                serverLevel.sendParticles(ParticleTypes.POOF, muzzle.x, muzzle.y - 0.2, muzzle.z,
                        10, 0.15, 0.15, 0.15, 0.03);
            }
        }

        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(cannon, level.isClientSide());
    }

    private static List<ItemStack> findAmmo(Player player) {
        List<ItemStack> result = new ArrayList<>();
        ItemStack offhand = player.getOffhandItem();
        if (isAmmo(offhand)) result.add(offhand);
        for (ItemStack stack : player.getInventory().items) {
            if (isAmmo(stack)) result.add(stack);
        }
        return result;
    }

    private static boolean isAmmo(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModItems.COMPOST.get());
    }

    private static ItemStack findGunpowder(Player player) {
        ItemStack offhand = player.getOffhandItem();
        if (offhand.is(Items.GUNPOWDER)) return offhand;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(Items.GUNPOWDER)) return stack;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.saplingcannon.compost_cannon.line1", COMPOST_PER_SHOT,
                CompostProjectile.SPLASH_RADIUS).withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("tooltip.saplingcannon.line2").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }
        });
    }
}
