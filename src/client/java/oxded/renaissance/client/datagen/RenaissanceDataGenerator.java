package oxded.renaissance.client.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import oxded.renaissance.datagen.*;
import oxded.renaissance.worldgen.WorldgenProvider;

public class RenaissanceDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        var pack = fabricDataGenerator.createPack();
		pack.addProvider(ModelProvider::new);
		pack.addProvider(WorldgenProvider::new);
		pack.addProvider(BlockLootTableProvider::new);
		pack.addProvider(BlockTagProvider::new);
		pack.addProvider(ItemTagProvider::new);
		pack.addProvider(RecipeProvider::new);
		pack.addProvider(AdvancementProvider::new);
		pack.addProvider(JukeboxSongProvider::new);
	}

	@Override
	public void buildRegistry(RegistrySetBuilder registryBuilder) {
		registryBuilder.add(Registries.TEMPLATE_POOL, WorldgenProvider::configureTemplatePools);
		registryBuilder.add(Registries.STRUCTURE, WorldgenProvider::configureStructures);
		registryBuilder.add(Registries.STRUCTURE_SET, WorldgenProvider::configureStructureSets);
	}
}
