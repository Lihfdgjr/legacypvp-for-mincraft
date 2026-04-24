package com.legacypvp.command;

import com.legacypvp.LegacyConfig;
import com.legacypvp.LegacyPvpPlugin;
import com.legacypvp.combat.AttackSpeedHandler;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class LegacyPvpCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("reload", "info");

    private final LegacyPvpPlugin plugin;
    private final LegacyConfig config;
    private final AttackSpeedHandler attackSpeedHandler;

    public LegacyPvpCommand(LegacyPvpPlugin plugin,
                            LegacyConfig config,
                            AttackSpeedHandler attackSpeedHandler) {
        this.plugin = plugin;
        this.config = config;
        this.attackSpeedHandler = attackSpeedHandler;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                             String label, String[] args) {
        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "reload" -> doReload(sender);
            case "info"   -> doInfo(sender);
            default       -> sendUsage(sender);
        }
        return true;
    }

    private void doReload(CommandSender sender) {
        config.reload();
        for (Player p : Bukkit.getOnlinePlayers()) {
            attackSpeedHandler.apply(p);
        }
        sender.sendMessage(Component.text("[LegacyPvp] Config reloaded.", NamedTextColor.GREEN));
    }

    private void doInfo(CommandSender sender) {
        sender.sendMessage(Component.text("========= LegacyPvp =========", NamedTextColor.GOLD));
        sender.sendMessage(row("Enabled", String.valueOf(config.isEnabled())));
        sender.sendMessage(row("Attack speed modifier", String.valueOf(config.getAttackSpeedValue())));
        sender.sendMessage(Component.text()
                .append(label("KB base")).append(value(config.getKbBase()))
                .append(label("  y-cap")).append(value(config.getKbYCap()))
                .append(label("  extra/lvl")).append(value(config.getKbExtraPerLevel()))
                .build());
        sender.sendMessage(row("Sword block",
                config.isSwordBlockEnabled()
                        ? "on (x" + config.getSwordBlockMultiplier() + ")"
                        : "off"));
        sender.sendMessage(row("Modern weapons", config.getModernWeapons().toString()));
    }

    private static Component row(String key, String val) {
        return Component.text()
                .append(label(key + ": "))
                .append(Component.text(val, NamedTextColor.WHITE))
                .build();
    }

    private static Component label(String text) {
        return Component.text(text, NamedTextColor.YELLOW);
    }

    private static Component value(Object v) {
        return Component.text(": ", NamedTextColor.YELLOW)
                .append(Component.text(String.valueOf(v), NamedTextColor.WHITE));
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(Component.text("Usage: /legacypvp <reload|info>", NamedTextColor.RED));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String alias, String[] args) {
        if (args.length == 1) {
            String prefix = args[0].toLowerCase();
            return SUBCOMMANDS.stream()
                    .filter(s -> s.startsWith(prefix))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
