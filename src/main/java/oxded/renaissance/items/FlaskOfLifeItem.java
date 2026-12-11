package oxded.renaissance.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.NonNull;
import oxded.renaissance.Renaissance;

import java.util.function.Consumer;

public class FlaskOfLifeItem extends Item {
    public FlaskOfLifeItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(@NonNull ItemStack itemStack, @NonNull TooltipContext tooltipContext, @NonNull TooltipDisplay tooltipDisplay, Consumer<Component> consumer, @NonNull TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable(String.format("item.%s.flask_of_life.tooltip", Renaissance.MOD_ID))
                .withStyle(ChatFormatting.GRAY));
    }
}
