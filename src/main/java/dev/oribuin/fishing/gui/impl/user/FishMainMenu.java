package dev.oribuin.fishing.gui.impl.user;

import dev.oribuin.fishing.FishingPlugin;
import dev.oribuin.fishing.config.item.ConstructComponent;
import dev.oribuin.fishing.config.item.ConstructType;
import dev.oribuin.fishing.config.item.ItemConstruct;
import dev.oribuin.fishing.gui.GuiConfig;
import dev.oribuin.fishing.gui.MenuItem;
import dev.oribuin.fishing.gui.PluginMenu;
import dev.oribuin.fishing.gui.impl.codex.impl.CodexMainMenu;
import dev.oribuin.fishing.model.fisher.Fisher;
import dev.oribuin.fishing.util.FishUtils;
import dev.oribuin.fishing.util.Placeholders;
import dev.triumphteam.gui.guis.Gui;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.function.Supplier;

public class FishMainMenu extends PluginMenu<Gui, FishMainMenu.Config> {

    /**
     * Creates a new menu for the plugin to use
     */
    public FishMainMenu(FishingPlugin plugin, Player player) {
        super(plugin, Config.class);
        this.gui = this.createMenu().get();

        Fisher fisher = plugin.getDataManager().get(player.getUniqueId());
        Placeholders placeholders = Placeholders.builder()
                .add("player", player.getName())
                .addAll(fisher.getPlaceholders())
                .build();

        this.setDummyIcons(placeholders);

        // region Place the gui items into the menu 
        this.config.getUserStats().place(this.gui, placeholders); // TODO: Open stats menu
        this.config.getGuttingStation().place(this.gui, placeholders, event -> {
            Player clicked = (Player) event.getWhoClicked();
            new FishGutMenu(plugin, clicked).open(clicked);
        });

        this.config.getSellingStation().place(this.gui, placeholders, event -> {
            Player clicked = (Player) event.getWhoClicked();
            new FishSellMenu(plugin, clicked).open(clicked);
        });

        this.config.getCodexMenu().place(this.gui, placeholders, event -> {
            Player clicked = (Player) event.getWhoClicked();
            new CodexMainMenu(this.plugin, clicked).open(clicked);
        });
        // endregion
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
    @SuppressWarnings({ "FieldMayBeFinal" })
    public static class Config extends GuiConfig {

        private final MenuItem userStats = ItemConstruct.of(Material.PLAYER_HEAD)
                .setName("<white>[<#94bc80><bold>Your Stats</bold><white>]")
                .setLore(
                        "<gray>Click here to view your current",
                        "<gray>fishing statistics",
                        "",
                        "<#94bc80>Information:",
                        " <#94bc80>- <white>Entropy: <#94bc80><entropy>",
                        " <#94bc80>- <white>Level: <#94bc80><level>",
                        " <#94bc80>- <white>Experience: <#94bc80><experience><gray>/<#94bc80><required_exp>",
                        " <#94bc80>- <white>Skill Points: <#94bc80><skill_points>"
                )
                .apply(x -> {
                    x.setGlowing(ConstructType.GLOWING.get());
                    x.setTexture(ConstructType.TEXTURE.getAnd(text -> text.setValue("player-<player>")));
                })
                .asMenuItem(4);

        private MenuItem guttingStation = ItemConstruct.of(Material.PAPER)
                .setName("<white>[<#94bc80><bold>Gut Fish</bold><white>]")
                .setLore(
                        " <#93bc80>| <white>Gut all of your fish to earn entropy",
                        " <#93bc80>| <white>to help you upgrade your gear",
                        " ",
                        " <#93bc80>» <white>Left click to proceed"
                )
                .apply(x -> {
                    x.setGlowing(ConstructType.GLOWING.get());
                    x.setModel(ConstructType.MODEL.getAnd(text -> text.setValue("minecraft:netherite_sword")));
                })
                .asMenuItem(19);

        private MenuItem sellingStation = ItemConstruct.of(Material.EMERALD)
                .setName("<white>[<#94bc80><bold>Selling Station</bold><white>]")
                .setLore(
                        " <#93bc80>| <white>Sell all of your fish",
                        " <#93bc80>| <white>for a profit",
                        " ",
                        " <#93bc80>» <white>Left click to proceed"
                )
                .asMenuItem(20);

        private MenuItem codexMenu = ItemConstruct.of(Material.KNOWLEDGE_BOOK)
                .setName("<white>[<#94bc80><bold>The Codex</bold><white>]")
                .setLore(
                        " <#93bc80>| <white>View all the important information",
                        " <#93bc80>| <white>about different features within",
                        " <#93bc80>| <white>the plugin for you to use",
                        " ",
                        " <#93bc80>» <white>Left click to proceed"
                )
                .asMenuItem(21);


        public Config() {
            this.title = "Fishing | Main Menu";
            this.rows = 5;
            this.dummyItems.add(new MenuItem(this.border, FishUtils.parseList("0-8", "36-44")));
        }

        public MenuItem getUserStats() {
            return userStats;
        }

        public MenuItem getGuttingStation() {
            return guttingStation;
        }

        public MenuItem getSellingStation() {
            return sellingStation;
        }

        public MenuItem getCodexMenu() {
            return codexMenu;
        }
    }
}
