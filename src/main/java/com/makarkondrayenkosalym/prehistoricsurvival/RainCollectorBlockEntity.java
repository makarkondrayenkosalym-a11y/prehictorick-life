package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A small open rain tub. One stored charge refills an empty leather flask. */
public final class RainCollectorBlockEntity extends BlockEntity {
    public static final int CAPACITY = 3;
    private static final int TICKS_PER_CHARGE = 2_400;
    private int water;
    private int rainTicks;

    public RainCollectorBlockEntity(BlockPos pos, BlockState state) {
        super(PrimitiveForaging.RAIN_COLLECTOR_BLOCK_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, RainCollectorBlockEntity collector) {
        if (level.isClientSide || level.getGameTime() % 20L != 0L) return;
        collector.syncWaterLevel();
        if (collector.water >= CAPACITY) return;
        if (level.isRainingAt(pos.above()) && level.canSeeSky(pos.above())) {
            collector.rainTicks += 20;
            int requiredTicks = CampBlockUpgrades.processingTicks(level, pos, TICKS_PER_CHARGE);
            if (collector.rainTicks >= requiredTicks) {
                collector.rainTicks -= requiredTicks;
                collector.water = Math.min(CAPACITY, collector.water + 1);
                collector.notifyUpdate();
            } else if (level.getGameTime() % 200L == 0L) {
                collector.setChanged();
            }
        }
    }

    public int storedWater() { return water; }

    public boolean fillFlask(ItemStack stack) {
        if (water <= 0 || !(stack.getItem() instanceof WaterskinItem)
                || WaterskinItem.waterUnits(stack) > 0) return false;
        water--;
        WaterskinItem.refillRainwater(stack);
        notifyUpdate();
        return true;
    }

    public int removeAllWater() {
        int result = water;
        water = 0;
        rainTicks = 0;
        setChanged();
        return result;
    }

    private void syncWaterLevel() {
        if (level == null || level.isClientSide) return;
        BlockState state = getBlockState();
        if (state.hasProperty(RainCollectorBlock.WATER_LEVEL)
                && state.getValue(RainCollectorBlock.WATER_LEVEL) != water) {
            level.setBlock(worldPosition, state.setValue(RainCollectorBlock.WATER_LEVEL, water), 3);
        }
    }

    private void notifyUpdate() {
        setChanged();
        if (level != null && !level.isClientSide) {
            syncWaterLevel();
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 3);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Water", water);
        tag.putInt("RainTicks", rainTicks);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        water = Math.max(0, Math.min(CAPACITY, tag.getInt("Water")));
        rainTicks = Math.max(0, Math.min(TICKS_PER_CHARGE - 1, tag.getInt("RainTicks")));
    }
}
