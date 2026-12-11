package oxded.renaissance.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import org.jspecify.annotations.NonNull;
import oxded.renaissance.Blocks;

import java.util.concurrent.CompletableFuture;

public class BlockTagProvider extends FabricTagProvider.BlockTagProvider {
    public BlockTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider wrapperLookup) {
        valueLookupBuilder(BlockTags.MINEABLE_WITH_PICKAXE).add(Blocks.STATUE, Blocks.TOMBSTONE);
        valueLookupBuilder(BlockTags.NEEDS_STONE_TOOL).add(Blocks.TOMBSTONE);
        valueLookupBuilder(BlockTags.NEEDS_DIAMOND_TOOL).add(Blocks.STATUE);
    }
}
