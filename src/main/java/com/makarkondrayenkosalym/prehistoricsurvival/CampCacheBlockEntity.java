package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Server-persistent camp cache inventory; stored food spoils at one-quarter speed. */
public final class CampCacheBlockEntity extends RandomizableContainerBlockEntity {
    private static final int SIZE = 27;
    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private boolean pauseAfterLoad;

    public CampCacheBlockEntity(BlockPos pos, BlockState state) {
        super(CampCacheRegistry.CAMP_CACHE_BLOCK_ENTITY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  CampCacheBlockEntity blockEntity) {
        if (level.isClientSide) return;
        long now = level.getServer().overworld().getGameTime();
        if (now % 200L == 0L) {
            blockEntity.advanceStoredFood(now);
        }
    }

    void ageStoredFoodNow() {
        if (this.level != null && !this.level.isClientSide) {
            advanceStoredFood(currentWorldTime());
        }
    }

    private long currentWorldTime() {
        if (this.level == null) return 0L;
        return this.level.getServer() == null
                ? this.level.getGameTime()
                : this.level.getServer().overworld().getGameTime();
    }

    private void advanceStoredFood(long now) {
        if (pauseAfterLoad) {
            for (ItemStack stack : items) {
                if (FoodPreservation.isPerishable(stack)) {
                    FoodPreservation.refreshTimestamp(stack, now);
                    FoodPreservation.markCampStored(stack);
                }
            }
            pauseAfterLoad = false;
            setChanged();
            return;
        }
        boolean changed = false;
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack stack = items.get(slot);
            if (stack.isEmpty() || !FoodPreservation.isPerishable(stack)) continue;

            if (!PrehistoricSurvival.isFoodSpoilageEnabled()) {
                FoodPreservation.refreshTimestamp(stack, now);
                FoodPreservation.markCampStored(stack);
                changed = true;
                continue;
            }

            items.set(slot, FoodPreservation.advanceStoredStack(stack, now));
            changed = true;
        }
        if (changed) setChanged();
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        // Account for the final quarter-speed interval before a provision leaves
        // camp storage; it must not be charged at full inventory spoilage speed.
        ageStoredFoodNow();
        ItemStack extracted = super.removeItem(slot, amount);
        FoodPreservation.clearCampStorage(extracted);
        return extracted;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ageStoredFoodNow();
        ItemStack extracted = super.removeItemNoUpdate(slot);
        FoodPreservation.clearCampStorage(extracted);
        return extracted;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (this.level != null && !this.level.isClientSide) {
            FoodPreservation.enterCampStorage(stack, currentWorldTime());
        }
        super.setItem(slot, stack);
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.prehistoric_survival.camp_cache");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        ageStoredFoodNow();
        return ChestMenu.threeRows(containerId, playerInventory, this);
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> stacks) {
        this.items = stacks;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items);
        this.pauseAfterLoad = true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        ageStoredFoodNow();
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, this.items);
    }
}
