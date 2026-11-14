package dev.oribuin.fishing.config.serializer;

import dev.oribuin.fishing.util.FishUtils;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.serialize.ScalarSerializer;

import java.lang.reflect.Type;
import java.util.function.Predicate;

public class ComponentSerializer extends ScalarSerializer<Component> {

    private static final ComponentSerializer INSTANCE = new ComponentSerializer();

    private ComponentSerializer() {
        super(Component.class);
    }

    @Override
    public Component deserialize(@NotNull Type type, Object obj) {
        return FishUtils.LEGACY_SERIALIZER.deserialize(obj.toString());
    }

    @Override
    protected @NotNull Object serialize(Component item, @NotNull Predicate<Class<?>> typeSupported) {
        return FishUtils.MINIMESSAGE.serialize(item);
    }

    public static ComponentSerializer getInstance() {
        return INSTANCE;
    }


}
