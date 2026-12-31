package com.thelongtravail.flourishing.newworld;

import com.thelongtravail.AspectTheme;
import com.thelongtravail.item.ItemSummary;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.TooltipFlag;
import com.thelongtravail.common.ItemCustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

public final class NewWorldItem extends Item {
    private static final String KEY = "TravailNewWorld";
    static final String GESTATION = "gestation";
    static final String ENTITY = "entity/";
    static final String BLOCK = "block/";

    public NewWorldItem() {
        super(new Properties().stacksTo(16).rarity(Rarity.RARE));
    }

    @Override
    public Component getName(ItemStack stack) {
        return AspectTheme.FLOURISHING.name(super.getName(stack));
    }

    // 单个标记区分孕育和两种记录，不保存被交换个体的数据。
    public static String imprint(ItemStack stack) {
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe();
        return tag == null ? "" : tag.getString(KEY);
    }

    static ItemStack marked(ItemStack stack, String value) {
        ItemStack result = stack.copyWithCount(1);
        ItemCustomData.update(result, tag -> tag.putString(KEY, value));
        return result;
    }

    static ItemStack cleared(ItemStack stack) {
        ItemStack result = stack.copyWithCount(1);
        ItemCustomData.update(result, tag -> tag.remove(KEY));
        return result;
    }

    static <T> T resolve(String mark, String prefix, Registry<T> registry) {
        if (!mark.startsWith(prefix)) return null;
        var id = ResourceLocation.tryParse(mark.substring(prefix.length()));
        return id == null ? null : registry.getOptional(id).orElse(null);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemSummary.append(stack, lines);
    }

    public record Description(String state, Component name) {}

    public static Description describe(ItemStack stack) {
        String mark = imprint(stack);
        if (mark.equals(GESTATION)) return new Description(GESTATION, null);
        if (mark.startsWith(ENTITY)) {
            var type = resolve(mark, ENTITY, BuiltInRegistries.ENTITY_TYPE);
            return new Description("entity", type == null
                    ? Component.literal(mark.substring(ENTITY.length())) : type.getDescription());
        }
        if (mark.startsWith(BLOCK)) {
            var block = resolve(mark, BLOCK, BuiltInRegistries.BLOCK);
            return new Description("block", block == null
                    ? Component.literal(mark.substring(BLOCK.length())) : block.getName());
        }
        return new Description("blank", null);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return !imprint(stack).isEmpty() || super.isFoil(stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            var shot = new NewWorldProjectile(level, player, stack);
            shot.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 1.5F, 1);
            if (!level.addFreshEntity(shot)) return InteractionResultHolder.fail(stack);
            level.playSound(null, player.blockPosition(), SoundEvents.SNOWBALL_THROW,
                    SoundSource.PLAYERS, 0.5F, 0.4F / (level.random.nextFloat() * 0.4F + 0.8F));
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
