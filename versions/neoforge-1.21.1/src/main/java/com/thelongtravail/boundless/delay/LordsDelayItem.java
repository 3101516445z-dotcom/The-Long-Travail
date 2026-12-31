package com.thelongtravail.boundless.delay;

import com.thelongtravail.AspectTheme;
import com.thelongtravail.item.ItemSummary;
import com.thelongtravail.network.TooltipConfigSync;
import com.thelongtravail.common.ItemCustomData;
import com.thelongtravail.compat.goety.FocusStaff;
import com.thelongtravail.compat.ironsspellbooks.DelayCasting;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

import java.util.List;

public class LordsDelayItem extends Item {
    private static final String MODE = "TravailDelayMode";
    public static final boolean IRON = ModList.get().isLoaded("irons_spellbooks");
    public static final boolean GOETY = ModList.get().isLoaded("goety");

    protected LordsDelayItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    @Override
    public Component getName(ItemStack stack) {
        return AspectTheme.BOUNDLESS.name(super.getName(stack));
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemSummary.append(stack, lines);
    }

    public static Item create() {
        return GOETY ? FocusStaff.newWand() : new LordsDelayItem();
    }

    // 模式只决定本次使用交给谁，聚晶的存放和选择始终由 Goety 管理。
    // 前三个序号是已保存的模式。禁用或缺失时只回退使用，不改写原选择。
    public enum Mode {
        TIME, SPELL, FOCUS, DISABLED;

        public String key() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private static final List<Mode> WITH_TIME = installedModes();
    private static final List<Mode> WITHOUT_TIME = WITH_TIME.size() == 1
            ? List.of(Mode.DISABLED) : WITH_TIME.subList(1, WITH_TIME.size());

    private static List<Mode> installedModes() {
        var modes = new java.util.ArrayList<Mode>();
        modes.add(Mode.TIME);
        if (IRON) modes.add(Mode.SPELL);
        if (GOETY) modes.add(Mode.FOCUS);
        return List.copyOf(modes);
    }

    public static List<Mode> modes() {
        return TooltipConfigSync.delayEnabled() ? WITH_TIME : WITHOUT_TIME;
    }

    public static Mode mode(ItemStack stack) {
        int value = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe().getByte(MODE);
        if (value == 1 && IRON) return Mode.SPELL;
        if (value == 2 && GOETY) return Mode.FOCUS;
        return modes().get(0);
    }

    public static boolean castsScrolls(ItemStack stack) {
        return stack.getItem() instanceof LordsDelayItem && mode(stack) == Mode.SPELL;
    }

    public static boolean controlsTime(ItemStack stack) {
        return stack.getItem() instanceof LordsDelayItem && mode(stack) == Mode.TIME;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack cursor, Slot slot,
            ClickAction action, Player player, SlotAccess access) {
        if (action != ClickAction.SECONDARY || !cursor.isEmpty()
                || slot.container != player.getInventory() || !slot.allowModification(player)
                || player.containerMenu != player.inventoryMenu || player.isUsingItem()) return false;
        var available = modes();
        if (available.size() < 2) return false;
        // 铁魔法施法时不一定进入原版使用状态，拦下本次右击以免拿起正在施法的法杖。
        if (castsScrolls(stack)
                && (player.getMainHandItem() == stack || player.getOffhandItem() == stack)
                && DelayCasting.isCasting(player)) return true;
        var next = available.get((available.indexOf(mode(stack)) + 1) % available.size());
        ItemCustomData.update(stack, tag -> tag.putByte(MODE, (byte) next.ordinal()));
        if (IRON) DelayCasting.select(stack, next == Mode.SPELL);
        slot.setChanged();
        return true;
    }

    public static void syncCasting(ItemStack stack) {
        if (IRON && stack.getItem() instanceof LordsDelayItem)
            DelayCasting.select(stack, mode(stack) == Mode.SPELL);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity actor, int slot, boolean selected) {
        if (!level.isClientSide && actor instanceof Player) syncCasting(stack);
    }

    // 用手中原栈进入各模组的使用流程，不复制魔杖或自行结算法术。
    protected Item caster(ItemStack stack) {
        return mode(stack) == Mode.SPELL ? DelayCasting.staff() : null;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Item caster = caster(stack);
        if (caster != null) return caster.use(level, player, hand);
        if (hand != InteractionHand.MAIN_HAND || !controlsTime(stack) || !Daylight.begin(player))
            return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        Item caster = caster(stack);
        return caster == null ? Integer.MAX_VALUE : caster.getUseDuration(stack, user);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        Item caster = caster(stack);
        return caster == null ? UseAnim.NONE : caster.getUseAnimation(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        Item caster = caster(stack);
        if (caster != null) caster.onUseTick(level, user, stack, remaining);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int remaining) {
        Item caster = caster(stack);
        if (caster != null) caster.releaseUsing(stack, level, user, remaining);
        else Daylight.release(user);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        Item caster = caster(stack);
        return caster == null ? stack : caster.finishUsingItem(stack, level, user);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (oldStack.is(this) && newStack.is(this)
                && mode(oldStack) == Mode.SPELL && mode(newStack) == Mode.SPELL)
            return slotChanged;
        return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return 20;
    }
}
