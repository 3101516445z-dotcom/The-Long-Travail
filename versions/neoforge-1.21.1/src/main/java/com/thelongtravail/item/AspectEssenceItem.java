package com.thelongtravail.item;

import com.thelongtravail.TravailAspect;
import com.thelongtravail.journey.JourneyOperations;
import com.thelongtravail.journey.JourneyService;
import com.thelongtravail.network.*;
import com.thelongtravail.text.ActionMessages;
import com.thelongtravail.text.TooltipStyle;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class AspectEssenceItem extends Item {
    private final TravailAspect aspect;

    public AspectEssenceItem(TravailAspect aspect) {
        super(new Properties().stacksTo(64).rarity(Rarity.RARE));
        this.aspect = aspect;
    }

    @Override
    public Component getName(ItemStack stack) {
        return com.thelongtravail.AspectTheme.forAspect(aspect).name(super.getName(stack));
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ItemSummary.append(stack, tooltip);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        if (player.getCooldowns().isOnCooldown(this))
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        if (player instanceof ServerPlayer serverPlayer) {
            var use = JourneyService.useEssence(serverPlayer, aspect, hand);
            var result = use.operation();
            player.displayClientMessage(feedback(use), true);
            if (!result.changed()) return InteractionResultHolder.fail(player.getItemInHand(hand));

            player.getCooldowns().addCooldown(this, 20);
            TravailNetwork.sendItemSound(
                    serverPlayer,
                    result.resetAspects().isEmpty()
                            ? ItemSoundCue.stone(aspect)
                            : ItemSoundCue.RENEWAL);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    private Component feedback(JourneyService.EssenceResult use) {
        var result = use.operation();
        boolean exhausted = result.status() == JourneyOperations.Status.ESSENCE_LIMIT;
        if (!result.changed() && !exhausted)
            return ActionMessages.text(
                    "message.the_long_travail.journey."
                            + result.status().name().toLowerCase(java.util.Locale.ROOT));

        var name = Component.translatable("aspect.the_long_travail." + aspect.id())
                .withStyle(style -> style.withColor(TooltipStyle.TITLE_COLOR));
        var progress = Component.literal(use.completed() + "/" + use.total())
                .withStyle(style -> style.withColor(TooltipStyle.ACCENT_COLOR));
        if (exhausted) return notice("journey.essence_limit", name, progress);

        boolean reset = !result.resetAspects().isEmpty();
        if (!reset && (result.afterMask() & aspect.mask()) != 0) {
            var witness = Component.translatable("state.the_long_travail.witness")
                    .withStyle(style -> style.withColor(TooltipStyle.ACCENT_COLOR));
            return notice("essence.witnessed", name, witness, progress);
        }
        if (use.limit() <= 0)
            return reset ? notice("essence.reset", name) : notice("essence.completed", name, progress);

        int color = use.remaining() == 0 ? 0xFF5555 : TooltipStyle.TITLE_COLOR;
        var remaining = Component.literal(use.remaining() + "/" + use.limit())
                .withStyle(style -> style.withColor(color));
        return reset ? notice("essence.redrawn", name, remaining)
                : notice("essence.progress", name, progress, remaining);
    }

    private static Component notice(String key, Object... args) {
        return Component.translatable("message.the_long_travail." + key, args)
                .withStyle(style -> style.withColor(TooltipStyle.BODY_COLOR));
    }
}
