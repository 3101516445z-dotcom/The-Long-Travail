package com.thelongtravail.valley.canopy;

import com.thelongtravail.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.*;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import java.util.Locale;

public final class CanopyBlock extends Block implements EntityBlock {
    public static final String ID = "treasure_beneath_the_canopy";
    public static final EnumProperty<Mode> MODE = EnumProperty.create("mode", Mode.class);

    public enum Mode implements StringRepresentable {
        MONSTER, ANIMAL, WATER, OTHER, ALL;

        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        static Mode group(MobCategory category) {
            return switch (category) {
                case MONSTER -> MONSTER;
                case AMBIENT, CREATURE -> ANIMAL;
                case WATER_AMBIENT, WATER_CREATURE, UNDERGROUND_WATER_CREATURE, AXOLOTLS -> WATER;
                case MISC -> null;
                default -> OTHER;
            };
        }

        public Component label() {
            return Component.translatable("message.the_long_travail.canopy.mode." + getSerializedName());
        }

        public static boolean hasOther() {
            for (var category : MobCategory.values()) if (group(category) == OTHER) return true;
            return false;
        }

        Mode available() {
            return this == OTHER && !hasOther() ? ALL : this;
        }

        Mode next() {
            return values()[(available().ordinal() + 1) % values().length].available();
        }
    }

    public CanopyBlock() {
        super(Properties.of().strength(1).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(MODE, Mode.MONSTER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MODE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CanopyBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != ModRegistry.CANOPY_ENTITY.get() ? null
                : (world, pos, block, entity) ->
                        ((CanopyBlockEntity) entity).tick((net.minecraft.server.level.ServerLevel) world, block);
    }

    // Forge 1.20.1 不支持有条件的方块掉落表，使用原版动态条目避免禁用后解析缺失 ID。
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        builder.withDynamicDrop(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this), output -> {
            ItemStack stack = new ItemStack(this);
            stack.getOrCreateTagElement(BlockItem.BLOCK_STATE_TAG)
                    .putString(MODE.getName(), state.getValue(MODE).getSerializedName());
            output.accept(stack);
        });
        return super.getDrops(state, builder);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof CanopyBlockEntity canopy ? canopy.signal : 0;
    }

    @Override
    public InteractionResult use(
            BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CanopyBlockEntity canopy) {
            Mode mode = state.getValue(MODE).available();
            if (player.isShiftKeyDown()) {
                mode = mode.next();
                level.setBlockAndUpdate(pos, state.setValue(MODE, mode));
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, .4F, 1);
            }
            player.displayClientMessage(canopy.status(level, mode), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
