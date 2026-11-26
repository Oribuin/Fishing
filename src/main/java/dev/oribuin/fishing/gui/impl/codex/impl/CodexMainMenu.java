package dev.oribuin.fishing.gui.impl.codex.impl;

import dev.oribuin.fishing.FishingPlugin;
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

public class CodexMainMenu extends PluginMenu<Gui, CodexMainMenu.Config> {

    /**
     * Creates a new menu for the plugin to use
     *
     * @param plugin The plugin instance
     */
    public CodexMainMenu(FishingPlugin plugin, @NotNull Player player) {
        super(plugin, Config.class);

        this.gui = this.createMenu().get();

        Fisher fisher = plugin.getDataManager().get(player.getUniqueId());
        Placeholders placeholders = Placeholders.builder()
                .add("player", player.getName())
                .addAll(fisher.getPlaceholders())
                .build();

        this.setDummyIcons(placeholders);

        this.config.getAugmentInfo().place(
                this.gui,
                placeholders,
                event -> new AugmentCodexMenu(this.plugin).open((Player) event.getWhoClicked())
        );
        
        this.config.getFishTierInfo().place(
                this.gui,
                placeholders,
                event -> new TierCodexMenu(this.plugin).open((Player) event.getWhoClicked())
        );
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

        private MenuItem augmentInfo = ItemConstruct.of(Material.FIREWORK_STAR)
                .setName("<white>[<#94bc80><bold>Augment Codex</bold><white>]")
                .setLore(
                        " <#93bc80>| <white>Learn about all the available",
                        " <#93bc80>| <white>augments in the game",
                        " ",
                        " <#93bc80>» <white>Left click to proceed"
                )
                .asMenuItem(10);

        private MenuItem fishTierInfo = ItemConstruct.of(Material.TROPICAL_FISH)
                .setName("<white>[<#94bc80><bold>Fish Codex</bold><white>]")
                .setLore(
                        " <#93bc80>| <white>Learn about all the available",
                        " <#93bc80>| <white>tiers of different fish in the game",
                        " ",
                        " <#93bc80>» <white>Left click to proceed"
                )
                .asMenuItem(11);


        public Config() {
            this.title = "Fishing | Codex";
            this.rows = 3;
            this.dummyItems.add(new MenuItem(this.border, FishUtils.parseList(
                    "0-26"
            )));

            this.dummyItems.add(
                    ItemConstruct.of(Material.GREEN_STAINED_GLASS_PANE)
                            .apply(x -> x.setTooltip(TOOLTIP.getAnd(HIDDEN)))
                            .asMenuItem(FishUtils.parseList("10-16"))
            );
        }

        public MenuItem getAugmentInfo() {
            return augmentInfo;
        }

        public MenuItem getFishTierInfo() {
            return fishTierInfo;
        }
    }


}
