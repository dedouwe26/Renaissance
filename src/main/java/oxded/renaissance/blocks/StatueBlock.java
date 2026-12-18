package oxded.renaissance.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import oxded.renaissance.Data;
import oxded.renaissance.MotionSystem;

import java.util.Map;

public class StatueBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<StatueBlock> CODEC = simpleCodec(StatueBlock::new);
    public static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(
            Shapes.or(
                    Block.box(1, 0.0, 1, 15, 2, 15),
                    Block.box(1, 2, 12, 15, 16, 15),
                    Block.box(3, 2, 4, 13, 17, 13)
            )
    );
    public static final Map<Direction, Vec3> DIRECTIONS = Map.of(Direction.NORTH, new Vec3(0, 0, -1), Direction.EAST, Vec3.X_AXIS, Direction.SOUTH, Vec3.Z_AXIS, Direction.WEST, new Vec3(-1, 0, 0));

    public StatueBlock(Properties properties) {
        super(properties);
    }

    public static Vec3 getDirection(BlockState state) {
        return DIRECTIONS.get(state.getValue(FACING));
    }

    @Override
    protected @NonNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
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

    @Override
    public float getExplosionResistance() {
        return Blocks.OBSIDIAN.getExplosionResistance();
    }

    @Override
    protected @NonNull InteractionResult useWithoutItem(@NonNull BlockState blockState, @NonNull Level level, @NonNull BlockPos blockPos, @NonNull Player player, @NonNull BlockHitResult blockHitResult) {
        if (!(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;
        if (!(level instanceof ServerLevel sl)) return InteractionResult.PASS;
        if (player.hasAttached(Data.PRAYING_DAY_ATTACHMENT)) {
            if (sl.getDayCount() < player.getAttached(Data.PRAYING_DAY_ATTACHMENT)) {
                sp.sendSystemMessage(Component.literal("They wouldn't admire my prayer just yet."), true);
                return InteractionResult.SUCCESS;
            }
        }
        sp.sendSystemMessage(Component.literal("I should probably pray..."), true);
        MotionSystem.startFor(sp, sl, blockPos);
        return InteractionResult.SUCCESS;
    }
}
