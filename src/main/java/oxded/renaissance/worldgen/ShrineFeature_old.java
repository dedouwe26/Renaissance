package oxded.renaissance.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import static oxded.renaissance.Blocks.STATUE;

public class ShrineFeature_old extends Feature<NoneFeatureConfiguration> {
    public ShrineFeature_old(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static class PlaceContext {
        private PlaceContext(WorldGenLevel world, Rotation rotation, BlockPos origin) {
            this.world = world;
            this.rotation = rotation;
            this.origin = origin;
        }

        private static Rotation reverse(Rotation in) {
            return switch (in) {
                case NONE -> Rotation.NONE;
                case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
                case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
                case CLOCKWISE_180 -> Rotation.CLOCKWISE_180;
                case null -> Rotation.NONE;
            };
        }


        final WorldGenLevel world;
        final Rotation rotation;
        private BlockPos origin;

        public boolean findOrigin() {
            origin = origin.above();
            while (canReplace(BlockPos.ZERO.below()) && origin.below().getY() > world.getMinY() + 2) {
                origin = origin.below();
            }
            if (!hasSupport(BlockPos.ZERO)) {
                return true;
            }
            return hasSurroundingWater(BlockPos.ZERO);
        }

        private BlockPos transformToWorld(BlockPos local) {
            return local.rotate(rotation).offset(origin);
        }
        private BlockPos transformToLocal(BlockPos world) {
            return world.subtract(origin).rotate(reverse(rotation));
        }

        public int getLevelHeight(int x, int z) {
            BlockPos worldPos = transformToWorld(new BlockPos(x, 0, z));
            int worldY = world.getHeight(Heightmap.Types.OCEAN_FLOOR, worldPos);
            return worldY - origin.getY();
        }

        public BlockState getBlockAt(BlockPos localOffset) {
            return world.getBlockState(transformToWorld(localOffset));
        }

        public boolean hasSurroundingWater(BlockPos local) {
            return world.isWaterAt(transformToWorld(local)) || world.isWaterAt(transformToWorld(local.below()));
        }

        public boolean hasSupport(BlockPos local) {
            var bottomBlock = transformToWorld(local.below());
            return world.getBlockState(bottomBlock).isFaceSturdy(world, bottomBlock, Direction.UP);
        }

        public boolean canPlace(BlockPos local) {
            return !(hasSurroundingWater(local)) && canReplace(local) && hasSupport(local);
        }

        public boolean canReplace(BlockPos local) {
            var worldPos = transformToWorld(local);
            return world.getBlockState(worldPos).canBeReplaced() || world.isEmptyBlock(worldPos);
        }

        public void place(BlockPos localOffset, BlockState state) {
            if (!canPlace(localOffset)) return;
            forcePlace(localOffset, state);
        }
        public void place(int localX, int localY, int localZ, BlockState state) {
            place(new BlockPos(localX, localY, localZ), state);
        }

        public void forcePlace(BlockPos localOffset, BlockState state) {
            world.setBlock(localOffset.rotate(rotation).offset(origin), state.rotate(rotation), Block.UPDATE_CLIENTS);
        }
        public void forcePlace(int localX, int localY, int localZ, BlockState state) {
            forcePlace(new BlockPos(localX, localY, localZ), state);
        }
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> featurePlaceContext) {
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        BlockPos blockPos = featurePlaceContext.origin().above();

        PlaceContext context = new PlaceContext(worldGenLevel, Rotation.getRandom(worldGenLevel.getRandom()), blockPos);
        if (context.findOrigin()) return false;

        context.forcePlace(0, 1, 0, STATUE.defaultBlockState());
        context.forcePlace(0, 0, 0, Blocks.MOSSY_COBBLESTONE.defaultBlockState());

        context.place(1, 0, 0, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        context.place(2, 0, 1, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        context.place(1, 1, 0, Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState());
        context.place(-1, 0, -1, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        context.place(0, 0, 1, Blocks.MOSS_CARPET.defaultBlockState());

        return true;
    }
}
