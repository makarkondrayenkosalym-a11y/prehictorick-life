package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** Stores the loaded log and mounted hand saw. Contents survive saves and block updates. */
public final class SawhorseBlockEntity extends BlockEntity {
    private ItemStack log = ItemStack.EMPTY;
    private ItemStack saw = ItemStack.EMPTY;

    public SawhorseBlockEntity(BlockPos pos, BlockState state) {
        super(PrimitiveForaging.SAWHORSE_BLOCK_ENTITY.get(), pos, state);
    }

    public boolean insertLog(ItemStack input, boolean creative) {
        if (!log.isEmpty() || !SawhorseBlock.isSupportedLog(input)) return false;
        log = input.copy(); log.setCount(1);
        if (!creative) input.shrink(1);
        notifyUpdate(); return true;
    }

    public boolean insertSaw(ItemStack input, boolean creative) {
        if (!saw.isEmpty() || !(input.getItem() instanceof HandSawItem)) return false;
        saw = input.copy(); saw.setCount(1);
        if (!creative) input.shrink(1);
        notifyUpdate(); return true;
    }

    public boolean hasLog() { return !log.isEmpty(); }
    public boolean hasSaw() { return !saw.isEmpty(); }
    public ItemStack getLog() { return log; }
    public ItemStack getSaw() { return saw; }

    public ItemStack takeLog() {
        ItemStack result = log; log = ItemStack.EMPTY; notifyUpdate(); return result;
    }

    public ItemStack takeSaw() {
        ItemStack result = saw; saw = ItemStack.EMPTY; notifyUpdate(); return result;
    }

    public void damageSaw(Player player) {
        if (saw.isEmpty()) return;
        saw.hurtAndBreak(1, player, entity -> {});
        if (saw.isEmpty()) saw = ItemStack.EMPTY;
        notifyUpdate();
    }

    public List<ItemStack> removeAll() {
        List<ItemStack> result = new ArrayList<>(2);
        if (!log.isEmpty()) result.add(log);
        if (!saw.isEmpty()) result.add(saw);
        log = ItemStack.EMPTY; saw = ItemStack.EMPTY; setChanged();
        return result;
    }

    private void notifyUpdate() {
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 3);
        }
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!log.isEmpty()) tag.put("StoredLog", log.save(new CompoundTag()));
        if (!saw.isEmpty()) tag.put("MountedSaw", saw.save(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        log = tag.contains("StoredLog", 10) ? ItemStack.of(tag.getCompound("StoredLog")) : ItemStack.EMPTY;
        saw = tag.contains("MountedSaw", 10) ? ItemStack.of(tag.getCompound("MountedSaw")) : ItemStack.EMPTY;
        if (!log.isEmpty()) log.setCount(1);
        if (!saw.isEmpty()) saw.setCount(1);
    }
}