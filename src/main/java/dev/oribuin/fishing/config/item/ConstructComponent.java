package dev.oribuin.fishing.config.item;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public interface ConstructComponent<T> {

    /**
     * Create a new item component type from the plugin
     *
     * @return item component type
     */
    @Nullable default T establish() {
        return null;
    }
    
    /**
     * Apply an {@link ConstructComponent} to an ItemStack
     *
     * @param stack The ItemStack to apply to
     */
    void apply(@NotNull ItemStack stack);

    /**
     * Clear an {@link ConstructComponent} from an ItemStack
     *
     * @param stack The ItemStack to apply to
     */
    void clear(@NotNull ItemStack stack);

}
