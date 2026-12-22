package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Material-based primitive progression. There is deliberately no artificial timer. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PrimitiveProgression {
    private static final String FLINT_HATCHET_MADE = "prehistoric_survival_flint_hatchet_made";
    private static final String BARK_FOUND = "prehistoric_survival_tree_bark_found";
    private static final String BARK_CORD_MADE = "prehistoric_survival_bark_cord_made";
    private static final String FLINT_PICKAXE_MADE = "prehistoric_survival_flint_pickaxe_made";
    private static final String ROUGH_STONE_FOUND = "prehistoric_survival_rough_stone_found";
    private static final String STONE_AXE_HEAD_MADE = "prehistoric_survival_stone_axe_head_made";
    private static final String STONE_PICKAXE_HEAD_MADE = "prehistoric_survival_stone_pickaxe_head_made";
    private static final String STONE_AGE_UNLOCKED = "prehistoric_survival_stone_age_unlocked";

    private PrimitiveProgression() {}

    public static boolean isStoneAgeUnlocked(Player player) {
        CompoundTag data = player.getPersistentData();
        return data.getBoolean(STONE_AGE_UNLOCKED)
                || hasItem(player, PrimitiveForaging.STONE_AXE_HEAD.get())
                || hasItem(player, PrimitiveForaging.STONE_PICKAXE_HEAD.get())
                || hasItem(player, PrimitiveForaging.STONE_HATCHET.get())
                || hasItem(player, PrimitiveForaging.STONE_PICKAXE.get())
                || hasItem(player, Items.STONE_AXE)
                || hasItem(player, Items.STONE_PICKAXE)
                || hasItem(player, Items.STONE_SHOVEL)
                || hasItem(player, Items.STONE_HOE);
    }

    private static boolean hasItem(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) return true;
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(item)) return true;
        }
        return false;
    }

    private static int countItem(Player player, Item item) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) count += stack.getCount();
        }
        return count;
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack output = event.getCrafting();
        CompoundTag data = player.getPersistentData();

        if (output.is(PrimitiveForaging.FLINT_HATCHET.get())) {
            data.putBoolean(FLINT_HATCHET_MADE, true);
        } else if (output.is(PrimitiveForaging.BARK_CORD.get())) {
            data.putBoolean(BARK_CORD_MADE, true);
        } else if (output.is(PrimitiveForaging.FLINT_PICKAXE.get())) {
            data.putBoolean(FLINT_PICKAXE_MADE, true);
        } else if (output.is(PrimitiveForaging.STONE_AXE_HEAD.get())) {
            data.putBoolean(STONE_AXE_HEAD_MADE, true);
            data.putBoolean(STONE_AGE_UNLOCKED, true);
        } else if (output.is(PrimitiveForaging.STONE_PICKAXE_HEAD.get())) {
            data.putBoolean(STONE_PICKAXE_HEAD_MADE, true);
            data.putBoolean(STONE_AGE_UNLOCKED, true);
        } else if (output.is(PrimitiveForaging.STONE_HATCHET.get())
                || output.is(PrimitiveForaging.STONE_PICKAXE.get())
                || output.is(Items.STONE_SHOVEL) || output.is(Items.STONE_HOE)) {
            data.putBoolean(STONE_AGE_UNLOCKED, true);
        }
    }

    @SubscribeEvent
    public static void onResourceHarvested(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        CompoundTag data = serverPlayer.getPersistentData();
        ItemStack held = player.getMainHandItem();
        if (event.getState().is(BlockTags.LOGS) && held.is(PrimitiveForaging.FLINT_HATCHET.get())) {
            data.putBoolean(BARK_FOUND, true);
        }
        if ((event.getState().is(BlockTags.BASE_STONE_OVERWORLD) || event.getState().is(Blocks.COBBLESTONE))
                && held.is(PrimitiveForaging.FLINT_PICKAXE.get())) {
            data.putBoolean(ROUGH_STONE_FOUND, true);
        }
    }

    @SubscribeEvent
    public static void preventEarlyStoneToolUse(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator() || isStoneAgeUnlocked(player)) return;

        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof DiggerItem digger) || digger.getTier().getLevel() < Tiers.STONE.getLevel()) {
            return;
        }

        event.setCanceled(true);
        long now = player.level().getGameTime();
        long lastHint = player.getPersistentData().getLong("prehistoric_survival_stone_tool_hint");
        if (now - lastHint >= 60L) {
            player.getPersistentData().putLong("prehistoric_survival_stone_tool_hint", now);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.stone_age.need_materials").withStyle(ChatFormatting.GRAY), true);
        }
    }

    @SubscribeEvent
    public static void preventWoodenPickaxeUse(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player.isCreative() || player.isSpectator()) return;
        Item held = player.getMainHandItem().getItem();
        if (held == Items.WOODEN_PICKAXE || held == Items.WOODEN_AXE
                || held == Items.WOODEN_SHOVEL || held == Items.WOODEN_HOE) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.primitive.wood_tools_disabled"), true);
        }
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("prehistoric")
                .then(Commands.literal("progression")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            sendProgress(player);
                            return 1;
                        })));
    }

    private static void sendProgress(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        boolean axeHead = data.getBoolean(STONE_AXE_HEAD_MADE)
                || hasItem(player, PrimitiveForaging.STONE_AXE_HEAD.get())
                || hasItem(player, PrimitiveForaging.STONE_HATCHET.get());
        boolean pickaxeHead = data.getBoolean(STONE_PICKAXE_HEAD_MADE)
                || hasItem(player, PrimitiveForaging.STONE_PICKAXE_HEAD.get())
                || hasItem(player, PrimitiveForaging.STONE_PICKAXE.get());
        boolean stoneUnlocked = isStoneAgeUnlocked(player);

        player.sendSystemMessage(Component.translatable(
                "message.prehistoric_survival.progress.title").withStyle(ChatFormatting.GOLD));
        sendStep(player, "flint_hatchet", data.getBoolean(FLINT_HATCHET_MADE)
                || hasItem(player, PrimitiveForaging.FLINT_HATCHET.get()));
        sendStep(player, "tree_bark", data.getBoolean(BARK_FOUND)
                || countItem(player, PrimitiveForaging.TREE_BARK.get()) > 0
                || data.getBoolean(BARK_CORD_MADE));
        sendStep(player, "flint_pickaxe", data.getBoolean(FLINT_PICKAXE_MADE)
                || hasItem(player, PrimitiveForaging.FLINT_PICKAXE.get()));
        sendStep(player, "rough_stone", data.getBoolean(ROUGH_STONE_FOUND)
                || countItem(player, PrimitiveForaging.ROUGH_STONE.get()) > 0
                || axeHead || pickaxeHead);
        sendStep(player, "stone_axe_head", axeHead);
        sendStep(player, "stone_pickaxe_head", pickaxeHead);
        sendStep(player, "stone_tools", stoneUnlocked);
        if (stoneUnlocked) {
            player.sendSystemMessage(Component.translatable(
                    "message.prehistoric_survival.progress.stone_unlocked").withStyle(ChatFormatting.GREEN));
        }
    }

    private static void sendStep(ServerPlayer player, String step, boolean complete) {
        player.sendSystemMessage(Component.translatable(
                "message.prehistoric_survival.progress." + step,
                Component.translatable(complete ? "message.prehistoric_survival.progress.done"
                        : "message.prehistoric_survival.progress.need")));
    }
}
