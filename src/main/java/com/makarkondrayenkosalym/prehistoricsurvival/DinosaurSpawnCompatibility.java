package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Compatibility bridge for Prehistoric Fauna's land dinosaurs.
 *
 * Its generic DinosaurEntity placement predicate accepts only dirt / sand / a
 * few of its own soils. Tectonic-style rocky terrain can therefore reject an
 * otherwise safe natural spawn. This bridge relaxes only that one predicate:
 * it is Overworld + NATURAL only, keeps the original light requirement, and
 * accepts only exposed natural ground with clear space and no fluid.
 *
 * Vanilla collision / entity-box validation and the natural mob cap still run
 * after this event. No entities are force-spawned and no chunks are loaded.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DinosaurSpawnCompatibility {
    private DinosaurSpawnCompatibility() {
    }

    @SubscribeEvent
    public static void onSpawnPlacementCheck(MobSpawnEvent.SpawnPlacementCheck event) {
        if (!PrehistoricSurvival.isDinosaurSpawnCompatibilityEnabled()
                || event.getSpawnType() != MobSpawnType.NATURAL
                || event.getDefaultResult()) {
            return;
        }

        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(event.getEntityType());
        if (id == null || !id.getNamespace().equals("prehistoricfauna")) return;
        var entityType = ForgeRegistries.ENTITY_TYPES.getValue(id);
        if (entityType == null
                || (entityType.getCategory() != MobCategory.CREATURE
                && entityType.getCategory() != MobCategory.MONSTER)) return;

        ServerLevel level = event.getLevel().getLevel();
        if (!level.dimension().equals(Level.OVERWORLD)) return;

        BlockPos pos = event.getPos();
        BlockPos groundPos = pos.below();
        if (!level.hasChunkAt(pos) || !level.hasChunkAt(groundPos)
                || !level.hasChunkAt(pos.above())) return;

        BlockState feet = level.getBlockState(pos);
        BlockState head = level.getBlockState(pos.above());
        BlockState ground = level.getBlockState(groundPos);

        if (!level.getFluidState(pos).isEmpty()
                || !level.getFluidState(pos.above()).isEmpty()
                || !feet.getCollisionShape(level, pos).isEmpty()
                || !head.getCollisionShape(level, pos.above()).isEmpty()
                || !ground.isFaceSturdy(level, groundPos, Direction.UP)) {
            return;
        }

        boolean naturalSurface = ground.is(BlockTags.DIRT)
                || ground.is(BlockTags.BASE_STONE_OVERWORLD)
                || ground.is(BlockTags.SAND)
                || ground.is(Blocks.GRAVEL)
                || ground.is(Blocks.PACKED_MUD)
                || ground.is(Blocks.MUD)
                || ground.is(Blocks.SNOW_BLOCK);
        if (!naturalSurface || level.getMaxLocalRawBrightness(pos) <= 8) return;

        // Only the restrictive Prehistoric Fauna soil result is overridden.
        // Vanilla's later obstruction checks, spawn caps and mob rules remain active.
        event.setResult(Event.Result.ALLOW);
    }
}
