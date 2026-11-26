package dev.oribuin.fishing.config.item.component;

import dev.oribuin.fishing.config.item.ConstructComponent;
import dev.oribuin.fishing.config.item.ItemConstruct;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static io.papermc.paper.datacomponent.DataComponentTypes.TOOLTIP_DISPLAY;
import static io.papermc.paper.datacomponent.DataComponentTypes.TOOLTIP_STYLE;

@ConfigSerializable
@SuppressWarnings({ "FieldMayBeFinal" })
public class TooltipItemType implements ConstructComponent<TooltipDisplay> {

    public static final Consumer<TooltipItemType> HIDDEN = x -> x.setVisible(false);
    private static final Registry<DataComponentType> REGISTRY = ItemConstruct.getRegistry().getRegistry(RegistryKey.DATA_COMPONENT_TYPE);

    private @Nullable Boolean visible;
    private @Nullable List<String> hiddenComponents;
    private @Nullable String style;
    private @Nullable Boolean enabled;

    /**
     * Create a new tooltip display stack
     */
    public TooltipItemType() {
        this.enabled = null;
        this.visible = null;
        this.hiddenComponents = new ArrayList<>();
        this.style = null;
    }

    /**
     * Create a new tooltip display stack
     *
     * @param visible          Whether the tooltip should be visible
     * @param hiddenComponents The hidden components
     */
    public TooltipItemType(boolean visible, @Nullable List<String> hiddenComponents, @Nullable String style) {
        this.visible = visible;
        this.hiddenComponents = hiddenComponents;
        this.style = style;
        this.enabled = true;
    }

    /**
     * Create a new tooltip display stack
     *
     * @param stack The stack to get it from
     */
    public static @Nullable TooltipItemType from(ItemStack stack) {
        if (stack == null) return null;

        TooltipDisplay display = stack.getData(TOOLTIP_DISPLAY);
        Key style = stack.getData(TOOLTIP_STYLE);
        List<String> components = new ArrayList<>();
        if (display != null) {
            components = display.hiddenComponents()
                    .stream()
                    .map(DataComponentType::getKey)
                    .map(NamespacedKey::asString)
                    .toList();
        }

        return new TooltipItemType(
                display != null && display.hideTooltip(),
                components,
                style != null ? style.asString() : null
        );

    }

    /**
     * Create a new item component type from the plugin
     *
     * @return item component type
     */
    @Override
    public @Nullable TooltipDisplay establish() {
        if (this.enabled == null || !this.enabled) return null;

        // check whether theres anything useful here
        boolean hasHidden = this.hiddenComponents != null && !this.hiddenComponents.isEmpty();
        if (!hasHidden && this.visible != null && this.visible) return null;

        List<String> components = new ArrayList<>();
        if (this.hiddenComponents != null) components.addAll(this.hiddenComponents);
        Set<DataComponentType> hiddenTypes = components.stream()
                .map(NamespacedKey::fromString)
                .filter(Objects::nonNull)
                .map(REGISTRY::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        return TooltipDisplay.tooltipDisplay()
                .hideTooltip(this.visible != null && !this.visible)
                .hiddenComponents(hiddenTypes)
                .build();
    }
    
    /**
     * Apply an {@link ConstructComponent} to an ItemStack
     *
     * @param stack The ItemStack to apply to
     */
    @Override
    public void apply(@NotNull ItemStack stack) {
        TooltipDisplay display = this.establish();
        if (display != null) stack.setData(TOOLTIP_DISPLAY, display);

        if (this.style != null) {
            NamespacedKey namespacedKey = NamespacedKey.fromString(this.style);
            if (namespacedKey != null) stack.setData(TOOLTIP_STYLE, namespacedKey);
        }
    }

    /**
     * Clear an {@link ConstructComponent} from an ItemStack
     *
     * @param stack The ItemStack to apply to
     */
    @Override
    public void clear(@NotNull ItemStack stack) {
        stack.unsetData(TOOLTIP_DISPLAY);
        stack.unsetData(TOOLTIP_STYLE);
    }

    public @Nullable Boolean isVisible() {
        return visible;
    }

    public TooltipItemType setVisible(boolean visible) {
        this.visible = visible;
        return this;
    }

    public @Nullable List<String> getHiddenComponents() {
        return hiddenComponents;
    }

    public TooltipItemType setHiddenComponents(List<String> hiddenComponents) {
        this.hiddenComponents = hiddenComponents;
        return this;
    }
}
