package oxded.renaissance.blocks;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Object2LongOpenCustomHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import oxded.renaissance.Items;
import oxded.renaissance.LimboSystem;
import oxded.renaissance.LiveSystem;

public class TombstoneBlock extends VerticalSlabBlock implements EntityBlock {
    public static final MapCodec<TombstoneBlock> CODEC = simpleCodec(TombstoneBlock::new);
    public TombstoneBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected @NonNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }


    @Override
    public @Nullable BlockEntity newBlockEntity(@NonNull BlockPos blockPos, @NonNull BlockState blockState) {
        return new TombstoneBlockEntity(blockPos, blockState);
    }

    @Override
    protected @NonNull InteractionResult useWithoutItem(@NonNull BlockState blockState, @NonNull Level level, @NonNull BlockPos blockPos, @NonNull Player player, @NonNull BlockHitResult blockHitResult) {
        if (!(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(blockPos) instanceof TombstoneBlockEntity be)) return InteractionResult.PASS;
        String name = be.getName();
        if (name == null) {
            sp.sendSystemMessage(Component.literal("This has nothing written on it, strange."), true);
        } else {
            sp.sendSystemMessage(Component.literal("This has ").append(Component.literal(name).withStyle(ChatFormatting.ITALIC)).append("'s name written on it."), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected @NonNull InteractionResult useItemOn(@NonNull ItemStack itemStack, @NonNull BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (LimboSystem.isInLimbo(player)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (itemStack.getItem() != Items.FLASK_OF_LIFE) return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
        if (!(level.getBlockEntity(blockPos) instanceof TombstoneBlockEntity be)) return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
        var uuid = be.getPlayerUUID();
        if (uuid == null) return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
        if (!(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer reviver)) return InteractionResult.SUCCESS;
        var revived = sl.getServer().getPlayerList().getPlayer(uuid);
        if (revived == null) {
            reviver.sendSystemMessage(Component.literal("This one's soul is not online..."), true);
            return InteractionResult.SUCCESS;
        }
        player.awardStat(Stats.ITEM_USED.get(itemStack.getItem()));
        itemStack.consume(1, player);
        LiveSystem.revive(reviver, revived, sl, blockPos, blockState.getValue(FACING).toYRot());
        return InteractionResult.SUCCESS;
    }

    @Override
    public float getExplosionResistance() {
        return Blocks.OBSIDIAN.getExplosionResistance();
    }
}
