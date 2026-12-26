package oxded.renaissance.worldgen;

import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import org.jspecify.annotations.NonNull;
import oxded.renaissance.Renaissance;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class WorldgenProvider extends FabricDynamicRegistryProvider {
    public static final ResourceKey<Structure> SHRINE_STRUCTURE = ResourceKey.create(Registries.STRUCTURE, Renaissance.id("shrine"));
    public static final ResourceKey<StructureSet> SHRINE_STRUCTURE_SET = ResourceKey.create(Registries.STRUCTURE_SET, Renaissance.id("shrine"));
    public static final ResourceKey<StructureTemplatePool> SHRINE_TEMPLATE_POOL = ResourceKey.create(Registries.TEMPLATE_POOL, Renaissance.id("shrine"));

    public WorldgenProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(HolderLookup.@NonNull Provider registries, Entries entries) {
        entries.addAll(registries.lookupOrThrow(Registries.TEMPLATE_POOL));
        entries.addAll(registries.lookupOrThrow(Registries.STRUCTURE));
        entries.addAll(registries.lookupOrThrow(Registries.STRUCTURE_SET));
    }

    public static void configureTemplatePools(BootstrapContext<StructureTemplatePool> context) {
        var templatePools = context.lookup(Registries.TEMPLATE_POOL);

        context.register(SHRINE_TEMPLATE_POOL, new StructureTemplatePool(
                templatePools.getOrThrow(
                        ResourceKey.create(Registries.TEMPLATE_POOL, Identifier.withDefaultNamespace("empty"))
                ),
                List.of(
                        Pair.of(
                                SinglePoolElement.single(Renaissance.MOD_ID+":shrine").apply(StructureTemplatePool.Projection.RIGID),
                                1
                        )
                )
        ));
    }

    public static void configureStructures(BootstrapContext<Structure> context) {
        var biomes = context.lookup(Registries.BIOME);
        context.register(SHRINE_STRUCTURE, new JigsawStructure(
                new Structure.StructureSettings.Builder(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.STONY_PEAKS),
                                biomes.getOrThrow(Biomes.MEADOW),
                                biomes.getOrThrow(Biomes.CHERRY_GROVE),
                                biomes.getOrThrow(Biomes.GROVE),
                                biomes.getOrThrow(Biomes.WINDSWEPT_HILLS),
                                biomes.getOrThrow(Biomes.WINDSWEPT_GRAVELLY_HILLS),
                                biomes.getOrThrow(Biomes.WINDSWEPT_FOREST),
                                biomes.getOrThrow(Biomes.OLD_GROWTH_PINE_TAIGA),
                                biomes.getOrThrow(Biomes.OLD_GROWTH_SPRUCE_TAIGA),
                                biomes.getOrThrow(Biomes.SNOWY_TAIGA)
                        )
                ).generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES).terrainAdapation(TerrainAdjustment.BEARD_THIN).build(),
                context.lookup(Registries.TEMPLATE_POOL).getOrThrow(SHRINE_TEMPLATE_POOL),
                1,
                ConstantHeight.of(new VerticalAnchor.Absolute(0)),
                false,
                Heightmap.Types.WORLD_SURFACE_WG
        ));
    }

    public static void configureStructureSets(BootstrapContext<StructureSet> context) {
        var structures = context.lookup(Registries.STRUCTURE);
        context.register(SHRINE_STRUCTURE_SET, new StructureSet(
                structures.getOrThrow(SHRINE_STRUCTURE),
                new RandomSpreadStructurePlacement(
                        15, 5,
                        RandomSpreadType.LINEAR,
                        1646207470
                )
        ));
    }

    @Override
    public @NonNull String getName() {
        return "World Generation";
    }
}
