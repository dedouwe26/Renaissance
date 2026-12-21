package oxded.renaissance.items;

import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import oxded.renaissance.Renaissance;

import java.util.function.Consumer;

public class ReapersScytheItem extends Item {
    public ReapersScytheItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canBeEnchantedWith(@NonNull ItemStack stack, Holder<Enchantment> enchantment, @NonNull EnchantingContext context) {
        return !enchantment.is(Enchantments.MENDING);
    }

    @Override
    public void appendHoverText(@NonNull ItemStack itemStack, @NonNull TooltipContext tooltipContext, @NonNull TooltipDisplay tooltipDisplay, Consumer<Component> consumer, @NonNull TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable(String.format("item.%s.reapers_scythe.tooltip", Renaissance.MOD_ID))
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean mineBlock(ItemStack itemStack, Level level, BlockState blockState, BlockPos blockPos, LivingEntity livingEntity) {
        if (blockState.is(BlockTags.CROPS)
                || blockState.is(BlockTags.FLOWERS)
                || blockState.is(BlockTags.SMALL_FLOWERS)
                || blockState.is(BlockTags.CAVE_VINES)
                || blockState.is(BlockTags.LEAVES)
                || blockState.is(BlockTags.SAPLINGS)
        ) return true;
        if (blockState.is(Blocks.VINE)) return true;
        return super.mineBlock(itemStack, level, blockState, blockPos, livingEntity);
    }
}
