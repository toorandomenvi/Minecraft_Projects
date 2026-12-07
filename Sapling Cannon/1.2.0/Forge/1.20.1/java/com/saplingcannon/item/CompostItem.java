package com.saplingcannon.item;

import com.saplingcannon.GrowthHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.FakePlayerFactory;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Works like bone meal, except saplings always grow into a tree in one go. */
public class CompostItem extends BoneMealItem {

    public CompostItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();

        if (GrowthHelper.isSapling(level.getBlockState(pos))) {
            if (level instanceof ServerLevel serverLevel) {
                Player player = context.getPlayer();
                Player actor = player != null ? player : FakePlayerFactory.getMinecraft(serverLevel);
                if (GrowthHelper.forceGrowSapling(serverLevel, pos, actor)) {
                    context.getItemInHand().shrink(1);
                    level.levelEvent(GrowthHelper.BONEMEAL_EFFECT, pos, 15);
                    return InteractionResult.CONSUME;
                }
                return InteractionResult.FAIL; // no room for the tree
            }
            return InteractionResult.SUCCESS;
        }
        // Anything else (grass, crops, flowers...): behave exactly like bone meal.
        return super.useOn(context);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.saplingcannon.compost").withStyle(ChatFormatting.GREEN));
    }
}
