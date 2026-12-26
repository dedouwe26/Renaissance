package oxded.renaissance;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import oxded.renaissance.datagen.JukeboxSongProvider;
import oxded.renaissance.items.FlaskOfLifeItem;
import oxded.renaissance.items.ReapersScytheItem;

import java.util.List;
import java.util.function.Function;

public final class Items {
    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(
                (itemGroup) -> {
                    itemGroup.accept(FLASK_OF_LIFE);
                });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(
                (itemGroup) -> {
                    itemGroup.accept(REAPERS_SCYTHE);
                }
        );
    }

    public static final ToolMaterial LIFE_ESSENCE_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 3, 6.0F, 3.0F, 18, Tags.ITEM_LIFE_ESSENCE);

    public static final FlaskOfLifeItem FLASK_OF_LIFE = register("flask_of_life", FlaskOfLifeItem::new, new Item.Properties());
    public static final ReapersScytheItem REAPERS_SCYTHE = register("reapers_scythe", ReapersScytheItem::new, scythe(new Item.Properties(), LIFE_ESSENCE_MATERIAL));

    public static final Item LIMBO_DISC = register("limbo_disc", Item::new, new Item.Properties().jukeboxPlayable(JukeboxSongProvider.LIMBO));

    public static Item.Properties scythe(Item.Properties properties, ToolMaterial material) {
        HolderGetter<Block> holderGetter = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
        return material.applyCommonProperties(properties)
                .component(
                        DataComponents.TOOL,
                        new Tool(
                                List.of(
                                        Tool.Rule.minesAndDrops(HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15.0F),
                                        Tool.Rule.overrideSpeed(holderGetter.getOrThrow(BlockTags.SWORD_INSTANTLY_MINES), Float.MAX_VALUE),
                                        Tool.Rule.overrideSpeed(holderGetter.getOrThrow(BlockTags.SWORD_EFFICIENT), 1.5F),
                                        Tool.Rule.deniesDrops(holderGetter.getOrThrow(material.incorrectBlocksForDrops())),
                                        Tool.Rule.minesAndDrops(holderGetter.getOrThrow(BlockTags.MINEABLE_WITH_HOE), material.speed())
                                ),
                                1.0F,
                                1,
                                true
                        )
                )
                .component(DataComponents.WEAPON, new Weapon(1, 0))
                .attributes(material.createToolAttributes(3.0F, -2.4F));
    }

    private static <T extends Item> T register(String name, Function<Item.Properties, T> itemFactory, Item.Properties settings) {
        // Create the item key.
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Renaissance.id(name));

        // Create the item instance.
        T item = itemFactory.apply(settings.setId(itemKey));

        // Register the item.
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);

        return item;
    }
}
