package com.thelongtravail.item;

import com.thelongtravail.text.ActionMessages;
import com.thelongtravail.common.ItemCustomData;
import com.thelongtravail.AspectTheme;
import com.thelongtravail.config.ThemeItemConfig;
import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.runtime.effects.EffectInsertion;
import com.thelongtravail.underworld.SpawnProtectionAccess;

import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.List;

public final class LastAffairsItem extends Item {
    public LastAffairsItem() {
        super(new Properties());
    }

    public static boolean spawn(ItemStack stack) {
        return stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA) && ItemCustomData.read(stack).getBoolean("ReturnToSpawn");
    }

    public static Component message(String suffix) {
        return ActionMessages.text("message.the_long_travail.last_affairs." + suffix);
    }

    @Override
    public Component getName(ItemStack stack) {
        return AspectTheme.DEEP_VALLEY.name(super.getName(stack));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity user) {
        return Math.max(
                1,
                (int)
                        Math.round(
                                (user.level().isClientSide
                                                ? ThemeItemConfig.display(
                                                        "last_affairs.holdSeconds")
                                                : ThemeItemConfig.get("last_affairs.holdSeconds"))
                                        * 20));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                ItemCustomData.update(stack, tag -> tag.putBoolean("ReturnToSpawn", !spawn(stack)));
                player.displayClientMessage(message(spawn(stack) ? "spawn" : "death"), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(entity instanceof ServerPlayer player)) return stack;
        GlobalPos destination;
        if (spawn(stack)) {
            var pos = player.getRespawnPosition();
            destination =
                    pos == null
                            ? GlobalPos.of(
                                    Level.OVERWORLD, player.server.overworld().getSharedSpawnPos())
                            : GlobalPos.of(player.getRespawnDimension(), pos);
        } else {
            destination = player.getLastDeathLocation().orElse(null);
            if (destination == null) {
                player.displayClientMessage(message("no_death"), true);
                return stack;
            }
        }
        var target = player.server.getLevel(destination.dimension());
        if (target == null) {
            player.displayClientMessage(message("dimension"), true);
            return stack;
        }
        var pos = destination.pos();
        player.teleportTo(
                target,
                pos.getX() + .5,
                pos.getY(),
                pos.getZ() + .5,
                player.getYRot(),
                player.getXRot());
        if (player.serverLevel() != target
                || player.position().distanceToSqr(pos.getX() + .5, pos.getY(), pos.getZ() + .5)
                        > .01) {
            player.displayClientMessage(message("failed"), true);
            return stack;
        }
        player.fallDistance = 0;
        int protection = ThemeItemConfig.ticks("last_affairs.spawnProtectionSeconds");
        if (protection > 0) ((SpawnProtectionAccess) player).travail$ensureProtection(protection);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        int ticks = ThemeItemConfig.ticks("last_affairs.revivalSeconds");
        if (ticks > 0)
            EffectInsertion.addOrGet(
                    player, new MobEffectInstance(ModRegistry.REVIVAL, ticks), null);
        return stack;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemSummary.append(stack, lines);
    }
}
