package oxded.renaissance.client.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.*;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NonNull;
import oxded.renaissance.Blocks;
import oxded.renaissance.Items;
import oxded.renaissance.Renaissance;
import oxded.renaissance.blocks.VerticalSlabBlock;

import java.util.Optional;

public class ModelProvider extends FabricModelProvider {
    public ModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(@NonNull BlockModelGenerators blockStateModelGenerator) {
        BlockStateModelGenerator.registerVerticalSlab(
                blockStateModelGenerator,
                Blocks.TOMBSTONE,
                BlockStateModelGenerator.verticalSlabTextures(Blocks.TOMBSTONE)
        );
        blockStateModelGenerator.createNonTemplateHorizontalBlock(Blocks.STATUE);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
        itemModelGenerator.generateFlatItem(Items.FLASK_OF_LIFE, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(Items.REAPERS_SCYTHE, ModelTemplates.FLAT_HANDHELD_ITEM);
    }

    public static class BlockStateModelGenerator {
        public static final ModelTemplate VERTICAL_SLAB = block("vertical_slab", TextureSlot.TEXTURE);

        //helper method for creating Models
        private static ModelTemplate block(String parent, TextureSlot... requiredTextureKeys) {
            return new ModelTemplate(Optional.of(Renaissance.id("block/"+parent)), Optional.empty(), requiredTextureKeys);
        }

        //helper method for creating Models with variants
        private static ModelTemplate block(String parent, String variant, TextureSlot... requiredTextureKeys) {
            return new ModelTemplate(Optional.of(Renaissance.id("block/"+parent)), Optional.of(variant), requiredTextureKeys);
        }

        public static TextureMapping verticalSlabTextures(Block block) {
            Identifier id = ModelLocationUtils.getModelLocation(block);
            return new TextureMapping()
                    .put(TextureSlot.TEXTURE, id);
        }

        private static BlockModelDefinitionGenerator createVerticalSlabBlockStates(Block vertSlabBlock, Identifier vertSlabId) {
            MultiVariant vertSlabModel = BlockModelGenerators.plainVariant(vertSlabId);
            return MultiVariantGenerator.dispatch(vertSlabBlock)
                    .with(PropertyDispatch.initial(VerticalSlabBlock.FACING)
                            .select(Direction.NORTH, vertSlabModel)
                            .select(Direction.EAST, vertSlabModel.with(BlockModelGenerators.Y_ROT_90))
                            .select(Direction.SOUTH, vertSlabModel.with(BlockModelGenerators.Y_ROT_180))
                            .select(Direction.WEST, vertSlabModel.with(BlockModelGenerators.Y_ROT_270))
                    );
        }

        public static void registerVerticalSlab(BlockModelGenerators generator, Block vertSlabBlock, TextureMapping textures) {
            Identifier slabModel = VERTICAL_SLAB.create(vertSlabBlock, textures, generator.modelOutput);
            generator.blockStateOutput.accept(createVerticalSlabBlockStates(vertSlabBlock, slabModel));
            generator.registerSimpleItemModel(vertSlabBlock, slabModel);
        }
    }
}
