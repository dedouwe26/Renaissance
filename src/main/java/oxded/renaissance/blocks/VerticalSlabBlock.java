package oxded.renaissance.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;

import java.util.Map;

public abstract class VerticalSlabBlock extends HorizontalDirectionalBlock {
    public static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(
            Block.box(0.0, 0.0, 8.0, 16.0, 16.0, 16.0)
    );
    public VerticalSlabBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NonNull VoxelShape getBlockSupportShape(BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected @NonNull VoxelShape getShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        return this.getBlockSupportShape(state, level, pos);
    }

    @Override
    protected @NonNull VoxelShape getCollisionShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        return this.getBlockSupportShape(state, level, pos);
    }

    @Override
    protected @NonNull VoxelShape getOcclusionShape(BlockState blockState) {
        return SHAPES.get(blockState.getValue(FACING));
    }
    @Override
    protected boolean useShapeForLightOcclusion(@NonNull BlockState blockState) {
        return true;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        return this.defaultBlockState().setValue(FACING, blockPlaceContext.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
