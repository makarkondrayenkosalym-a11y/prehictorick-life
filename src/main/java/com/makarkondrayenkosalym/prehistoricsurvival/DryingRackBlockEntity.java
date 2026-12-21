package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** Six independently timed food slots. Drying pauses while the rack is exposed to the sky. */
public final class DryingRackBlockEntity extends BlockEntity {
    public static final int SLOT_COUNT = 6;
    public static final int DRYING_TICKS = 12_000; // ten in-game minutes

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final int[] progress = new int[SLOT_COUNT];

    public DryingRackBlockEntity(BlockPos pos, BlockState state) {
        super(PrimitiveForaging.DRYING_RACK_BLOCK_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, DryingRackBlockEntity rack) {
        if (level.isClientSide || level.getGameTime() % 20L != 0L || level.canSeeSky(pos.above())) return;
        boolean changed = false;
        boolean visualChanged = false;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            ItemStack raw = rack.items.get(slot);
            if (raw.isEmpty() || rack.progress[slot] >= DRYING_TICKS) continue;
            rack.progress[slot] = Math.min(DRYING_TICKS, rack.progress[slot] + 20);
            if (rack.progress[slot] >= DRYING_TICKS) {
                ItemStack preserved = MeatRegistry.driedVariant(raw);
                if (preserved.isEmpty()) {
                    rack.items.set(slot, ItemStack.EMPTY);
                    rack.progress[slot] = 0;
                } else {
                    if (raw.hasTag() && raw.getTag().getBoolean(MeatFoodItem.CLEAN_HARVEST_TAG)) {
                        preserved.getOrCreateTag().putBoolean(MeatFoodItem.CLEAN_HARVEST_TAG, true);
                    }
                    FoodPreservation.stampIfMissing(preserved, level.getGameTime());
                    rack.items.set(slot, preserved);
                }
                visualChanged = true;
            }
            changed = true;
        }
        if (changed) rack.setChanged();
        if (visualChanged) rack.notifyUpdate();
    }

    public int addFood(ItemStack input, int maximum, boolean creative) {
        if (input.isEmpty() || maximum <= 0 || MeatRegistry.driedVariant(input).isEmpty()) return 0;
        int inserted = 0;
        for (int slot = 0; slot < SLOT_COUNT && inserted < maximum; slot++) {
            if (!items.get(slot).isEmpty()) continue;
            ItemStack one = input.copy();
            one.setCount(1);
            items.set(slot, one);
            progress[slot] = 0;
            inserted++;
        }
        if (inserted > 0) {
            if (!creative) input.shrink(inserted);
            notifyUpdate();
        }
        return inserted;
    }

    public List<ItemStack> takeReady(int maximum) {
        List<ItemStack> result = new ArrayList<>();
        if (maximum <= 0) return result;
        for (int slot = 0; slot < SLOT_COUNT && result.size() < maximum; slot++) {
            if (items.get(slot).isEmpty() || progress[slot] < DRYING_TICKS) continue;
            result.add(items.get(slot).copy());
            items.set(slot, ItemStack.EMPTY);
            progress[slot] = 0;
        }
        if (!result.isEmpty()) notifyUpdate();
        return result;
    }

    public ItemStack getItem(int slot) {
        return slot < 0 || slot >= SLOT_COUNT ? ItemStack.EMPTY : items.get(slot);
    }

    public int getProgress(int slot) {
        return slot < 0 || slot >= SLOT_COUNT ? 0 : progress[slot];
    }

    public int occupiedCount() {
        int count = 0;
        for (ItemStack item : items) if (!item.isEmpty()) count++;
        return count;
    }

    public int readyCount() {
        int count = 0;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (!items.get(slot).isEmpty() && progress[slot] >= DRYING_TICKS) count++;
        }
        return count;
    }

    private void notifyUpdate() {
        setChanged();
        if (level != null && !level.isClientSide) {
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
        ContainerHelper.saveAllItems(tag, items);
        tag.putIntArray("DryingProgress", progress);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ContainerHelper.loadAllItems(tag, items);
        int[] saved = tag.getIntArray("DryingProgress");
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            progress[slot] = slot < saved.length
                    ? Math.max(0, Math.min(DRYING_TICKS, saved[slot])) : 0;
            if (items.get(slot).isEmpty()) progress[slot] = 0;
        }
    }
}
