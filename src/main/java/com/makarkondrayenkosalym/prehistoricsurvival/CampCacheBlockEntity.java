package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Server-persistent camp cache inventory; stored food spoils at one-quarter speed. */
public final class CampCacheBlockEntity extends RandomizableContainerBlockEntity {
    private static final int SIZE = 27;
    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private boolean pauseAfterLoad;
    private int insulationTier;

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
                    FoodPreservation.markCampStored(stack, storageRate());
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
                FoodPreservation.markCampStored(stack, storageRate());
                changed = true;
                continue;
            }

            items.set(slot, FoodPreservation.advanceStoredStack(stack, now, storageRate()));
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
            FoodPreservation.enterCampStorage(stack, currentWorldTime(), storageRate());
        }
        super.setItem(slot, stack);
    }

    /** Current spoilage multiplier: 25% by default, 18% with hide lining, 12% sealed. */
    public double storageRate() {
        return switch (insulationTier) {
            case 1 -> 0.18D;
            case 2 -> 0.12D;
            default -> 0.25D;
        };
    }

    /** Shift-right-click installs better insulation without opening the inventory menu. */
    public void tryUpgradeInsulation(Player player) {
        if (insulationTier >= 2) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.camp_cache.max").withStyle(ChatFormatting.GREEN), true);
            return;
        }

        Item[] materials = insulationTier == 0
                ? new Item[]{Items.LEATHER, Items.STRING}
                : new Item[]{CampExpansion.TANNED_HIDE.get(), Items.CHARCOAL};
        int[] amounts = insulationTier == 0 ? new int[]{8, 4} : new int[]{6, 4};

        if (!player.getAbilities().instabuild) {
            for (int i = 0; i < materials.length; i++) {
                if (count(player, materials[i]) < amounts[i]) {
                    player.displayClientMessage(Component.translatable(
                            insulationTier == 0
                                    ? "message.prehistoric_survival.camp_cache.materials.basic"
                                    : "message.prehistoric_survival.camp_cache.materials.sealed")
                            .withStyle(ChatFormatting.RED), true);
                    return;
                }
            }
        }

        // Finish ageing at the old rate before changing the insulation tier.
        ageStoredFoodNow();
        if (!player.getAbilities().instabuild) {
            for (int i = 0; i < materials.length; i++) consume(player, materials[i], amounts[i]);
        }
        insulationTier++;
        for (ItemStack stack : items) FoodPreservation.markCampStored(stack, storageRate());
        setChanged();
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.ARMOR_EQUIP_LEATHER,
                    SoundSource.BLOCKS, 0.8F, 0.9F + insulationTier * 0.12F);
        }
        player.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.camp_cache.upgraded", insulationTier,
                Math.round(storageRate() * 100.0D)).withStyle(ChatFormatting.GREEN), true);
    }

    private static int count(Player player, Item item) {
        int total = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private static void consume(Player player, Item item, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.is(item)) continue;
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
        }
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.prehistoric_survival.camp_cache", insulationTier);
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
        this.insulationTier = Math.max(0, Math.min(2, tag.getInt("InsulationTier")));
        this.pauseAfterLoad = true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        ageStoredFoodNow();
        tag.putInt("InsulationTier", insulationTier);
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, this.items);
    }
}
