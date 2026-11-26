package dev.oribuin.fishing.gui.impl.augment;

import dev.oribuin.fishing.FishingPlugin;
import dev.oribuin.fishing.config.TextMessage;
import dev.oribuin.fishing.config.item.ConstructType;
import dev.oribuin.fishing.config.item.ItemConstruct;
import dev.oribuin.fishing.gui.GuiConfig;
import dev.oribuin.fishing.gui.MenuItem;
import dev.oribuin.fishing.gui.PluginMenu;
import dev.oribuin.fishing.model.fisher.Fisher;
import dev.oribuin.fishing.util.FishUtils;
import dev.oribuin.fishing.util.Placeholders;
import dev.triumphteam.gui.guis.Gui;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.function.Supplier;

import static dev.oribuin.fishing.config.item.ConstructType.TOOLTIP;
import static dev.oribuin.fishing.config.item.component.TooltipItemType.HIDDEN;

public class AugmentMainMenu extends PluginMenu<Gui, AugmentMainMenu.Config> {
    
    /**
     * Creates a new menu for the plugin to use
     *
     * @param plugin      The plugin instance
     */
    public AugmentMainMenu(FishingPlugin plugin, @NotNull Player player) {
        super(plugin, Config.class);

        this.gui = this.createMenu().get();

        Fisher fisher = plugin.getDataManager().get(player.getUniqueId());
        Placeholders placeholders = Placeholders.builder()
                .add("player", player.getName())
                .addAll(fisher.getPlaceholders())
                .build();

        this.setDummyIcons(placeholders);
        
        // TODO: Augment Applying Menu
        // TODO: Augment Codex Menu
        // TODO: Augment Upgrading
    }

    /**
     * Creates the menu for the plugin
     *
     * @return the resulting menu
     */
    @Override
    public Supplier<Gui> createMenu() {
        return () -> Gui.gui()
                .title(Component.text(this.config.getTitle()))
                .rows(this.config.getRows())
                .disableAllInteractions()
                .create();
    }

    @ConfigSerializable
    @SuppressWarnings({ "FieldMayBeFinal", "FieldCanBeLocal" })
    public static class Config extends GuiConfig {
        
        public Config() {
            this.title = "Fishing | Augments";
            this.rows = 5;
            this.dummyItems.add(new MenuItem(this.border, FishUtils.parseList(
                    "0-8",
                    "36-44"
            )));
            this.dummyItems.add(new MenuItem(ItemConstruct.of(Material.GRAY_STAINED_GLASS_PANE)
                    .apply(x -> x.setTooltip(TOOLTIP.getAnd(HIDDEN))),
                    FishUtils.parseList("9-19", "21", "22", "23", "25-35")
            ));
            this.dummyItems.add(
                    ItemConstruct.of(Material.GREEN_STAINED_GLASS_PANE)
                            .apply(x -> x.setTooltip(TOOLTIP.getAnd(HIDDEN)))
                            .asMenuItem(29, 33)
            );
        }
    }
}
