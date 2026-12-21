package oxded.renaissance;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class Tags {
    public static final TagKey<Item> ITEM_LIFE_ESSENCE = bindItem("life_essence");

    private static TagKey<Item> bindItem(String name) {
        return TagKey.create(Registries.ITEM, Renaissance.id(name));
    }
}
