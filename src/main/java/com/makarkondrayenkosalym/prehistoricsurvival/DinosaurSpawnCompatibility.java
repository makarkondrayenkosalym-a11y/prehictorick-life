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

import java.util.Set;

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
    private static final Set<String> COMPATIBLE_LAND_DINOSAURS = Set.of(
            "prehistoricfauna:ankylosaurus", "prehistoricfauna:anzu",
            "prehistoricfauna:dakotaraptor", "prehistoricfauna:edmontosaurus",
            "prehistoricfauna:ornithomimus", "prehistoricfauna:pachycephalosaurus",
            "prehistoricfauna:thescelosaurus", "prehistoricfauna:triceratops",
            "prehistoricfauna:tyrannosaurus", "prehistoricfauna:aepyornithomimus",
            "prehistoricfauna:byronosaurus", "prehistoricfauna:citipati",
            "prehistoricfauna:goyocephale", "prehistoricfauna:halszkaraptor",
            "prehistoricfauna:oviraptor", "prehistoricfauna:pinacosaurus",
            "prehistoricfauna:plesiohadros", "prehistoricfauna:protoceratops",
            "prehistoricfauna:udanoceratops", "prehistoricfauna:telmasaurus",
            "prehistoricfauna:velociraptor", "prehistoricfauna:beipiaosaurus",
            "prehistoricfauna:dilong", "prehistoricfauna:incisivosaurus",
            "prehistoricfauna:jinzhousaurus", "prehistoricfauna:psittacosaurus",
            "prehistoricfauna:ruixinia", "prehistoricfauna:sinosauropteryx",
            "prehistoricfauna:yutyrannus", "prehistoricfauna:dilophosaurus",
            "prehistoricfauna:kayentavenator", "prehistoricfauna:megapnosaurus",
            "prehistoricfauna:sarahsaurus", "prehistoricfauna:scelidosaurus",
            "prehistoricfauna:scutellosaurus", "prehistoricfauna:allosaurus",
            "prehistoricfauna:brachiosaurus", "prehistoricfauna:brontosaurus",
            "prehistoricfauna:camptosaurus", "prehistoricfauna:camarasaurus",
            "prehistoricfauna:ceratosaurus", "prehistoricfauna:dryosaurus",
            "prehistoricfauna:eilenodon", "prehistoricfauna:gargoyleosaurus",
            "prehistoricfauna:hesperornithoides", "prehistoricfauna:stegosaurus",
            "prehistoricfauna:suuwassea", "prehistoricfauna:tanycolagreus",
            "prehistoricfauna:torvosaurus", "prehistoricfauna:abrosaurus",
            "prehistoricfauna:agilisaurus", "prehistoricfauna:bashanosaurus",
            "prehistoricfauna:chuandongocoelurus", "prehistoricfauna:gigantspinosaurus",
            "prehistoricfauna:huayangosaurus", "prehistoricfauna:mamenchisaurus",
            "prehistoricfauna:omeisaurus", "prehistoricfauna:sinraptor",
            "prehistoricfauna:shunosaurus", "prehistoricfauna:tuojiangosaurus",
            "prehistoricfauna:yandusaurus", "prehistoricfauna:yangchuanosaurus",
            "prehistoricfauna:coelophysis", "prehistoricfauna:desmatosuchus",
            "prehistoricfauna:placerias", "prehistoricfauna:poposaurus",
            "prehistoricfauna:postosuchus", "prehistoricfauna:trilophosaurus",
            "prehistoricfauna:typothorax", "prehistoricfauna:chromogisaurus",
            "prehistoricfauna:exaeretodon", "prehistoricfauna:herrerasaurus",
            "prehistoricfauna:hyperodapedon", "prehistoricfauna:ischigualastia",
            "prehistoricfauna:saurosuchus", "prehistoricfauna:sillosuchus"
    );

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
        if (id == null || !COMPATIBLE_LAND_DINOSAURS.contains(id.toString())) return;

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
                || !head.getCollisionShape(level, pos.above()).isEmpty()) {
            return;
        }

        // Accept a thin snow cover only when the underlying block is natural,
        // sturdy Overworld terrain; never turn player-made surfaces into spawn pads.
        BlockPos supportPos = ground.is(Blocks.SNOW) ? groundPos.below() : groundPos;
        if (!level.hasChunkAt(supportPos)) return;
        BlockState support = level.getBlockState(supportPos);
        if (!support.isFaceSturdy(level, supportPos, Direction.UP)) return;

        boolean naturalSurface = support.is(BlockTags.DIRT)
                || support.is(BlockTags.BASE_STONE_OVERWORLD)
                || support.is(BlockTags.SAND)
                || support.is(Blocks.GRAVEL)
                || support.is(Blocks.PACKED_MUD)
                || support.is(Blocks.MUD)
                || support.is(Blocks.SNOW_BLOCK);
        int light = level.getMaxLocalRawBrightness(pos);
        boolean validLight = event.getEntityType().getCategory() == MobCategory.MONSTER
                ? light <= 7
                : light > 0;
        if (!naturalSurface || !validLight) return;

        // Only the restrictive Prehistoric Fauna soil result is overridden.
        // Vanilla's later obstruction checks, spawn caps and mob rules remain active.
        event.setResult(Event.Result.ALLOW);
    }
}
