package oxded.renaissance.client.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import oxded.renaissance.datagen.BlockLootTableProvider;
import oxded.renaissance.datagen.BlockTagProvider;
import oxded.renaissance.datagen.ItemTagProvider;
import oxded.renaissance.datagen.RecipeProvider;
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
	}
}
