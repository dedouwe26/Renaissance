package oxded.renaissance;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.impl.attachment.AttachmentTypeImpl;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

public final class Data {
    public static void initialize() {

    }

    public static final AttachmentType<Integer> LIVES_ATTACHMENT = AttachmentRegistry.create(Renaissance.id("lives"),
            builder -> builder
                    .initializer(() -> Config.MAX_LIVES)
                    .persistent(Codec.INT).copyOnDeath()
                    .syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.all())
    );
    public static final AttachmentType<Long> PRAYING_DAY_ATTACHMENT = AttachmentRegistry.create(Renaissance.id("praying_day"),
            builder -> builder
                    .persistent(Codec.LONG).copyOnDeath());

    public static final DataComponentType<String> NAME_COMPONENT = registerComponent("name", Codec.STRING, ByteBufCodecs.STRING_UTF8);
    public static final DataComponentType<UUID> OWNER_COMPONENT = registerComponent("owner", UUIDUtil.CODEC, UUIDUtil.STREAM_CODEC);

    private static <T> DataComponentType<T> registerComponent(String id, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> networkCodec) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Renaissance.id(id), DataComponentType.<T>builder().persistent(codec).networkSynchronized(networkCodec).build());
    }
}
