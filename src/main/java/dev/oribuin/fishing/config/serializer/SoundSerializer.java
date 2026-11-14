package dev.oribuin.fishing.config.serializer;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.configurate.serialize.ScalarSerializer;

import java.lang.reflect.Type;
import java.util.function.Predicate;

@SuppressWarnings("removal")
public class SoundSerializer extends ScalarSerializer<Sound> {

    private static final RegistryAccess REGISTRY = RegistryAccess.registryAccess();
    private static final SoundSerializer INSTANCE = new SoundSerializer();

    private SoundSerializer() {
        super(Sound.class);
    }

    @Override
    public @Nullable Sound deserialize(@NotNull Type type, Object obj) {
        String name = obj.toString();
        Registry<Sound> sounds = REGISTRY.getRegistry(RegistryKey.SOUND_EVENT);
        NamespacedKey key = NamespacedKey.fromString(name);
        if (key == null) return null;

        return sounds.get(key);
    }

    @Override
    protected @NotNull Object serialize(Sound item, @NotNull Predicate<Class<?>> typeSupported) {
        return item.key().value();
    }

    public static SoundSerializer getInstance() {
        return INSTANCE;
    }

}
