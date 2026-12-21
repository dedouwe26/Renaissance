package oxded.renaissance.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

import static oxded.renaissance.Items.FLASK_OF_LIFE;
import static oxded.renaissance.Items.REAPERS_SCYTHE;

public class RecipeProvider extends FabricRecipeProvider {
    public RecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected net.minecraft.data.recipes.RecipeProvider createRecipeProvider(HolderLookup.Provider registryLookup, RecipeOutput exporter) {
        return new net.minecraft.data.recipes.RecipeProvider(registryLookup, exporter) {
            @Override
            public void buildRecipes() {
                HolderLookup.RegistryLookup<Item> itemLookup = registries.lookupOrThrow(Registries.ITEM);
                shaped(RecipeCategory.COMBAT, REAPERS_SCYTHE, 1)
                        .pattern("oou")
                        .pattern(" l ")
                        .pattern("l  ")
                        .define('o', ItemTags.DIAMOND_TOOL_MATERIALS)
                        .define('u', FLASK_OF_LIFE)
                        .define('l', Items.STICK)
                        .unlockedBy(getHasName(FLASK_OF_LIFE), has(FLASK_OF_LIFE))
                        .save(output);
            }
        };
    }

    @Override
    public String getName() {
        return "Renaissance Recipe Provider";
    }
}
