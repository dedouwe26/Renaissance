package oxded.renaissance.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import org.jspecify.annotations.NonNull;
import oxded.renaissance.Items;
import oxded.renaissance.Tags;

import java.util.concurrent.CompletableFuture;

public class ItemTagProvider extends FabricTagProvider.ItemTagProvider {

    public ItemTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider wrapperLookup) {
        valueLookupBuilder(Tags.ITEM_LIFE_ESSENCE).add(Items.FLASK_OF_LIFE);
        valueLookupBuilder(ItemTags.WEAPON_ENCHANTABLE).add(Items.REAPERS_SCYTHE);
        valueLookupBuilder(ItemTags.SWORDS).add(Items.REAPERS_SCYTHE);
        valueLookupBuilder(ItemTags.HOES).add(Items.REAPERS_SCYTHE);
    }
}
