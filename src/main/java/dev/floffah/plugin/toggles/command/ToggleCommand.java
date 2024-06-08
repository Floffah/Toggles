package dev.floffah.plugin.toggles.command;

import dev.floffah.plugin.toggles.Toggles;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import net.luckperms.api.node.NodeType;
import net.luckperms.api.node.types.PermissionNode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ToggleCommand implements
        CommandExecutor, TabExecutor {
    Toggles main;

    public ToggleCommand(Toggles main) {
        this.main = main;
    }

    public boolean hasLPPermission(User u, String perm) {
        Set<PermissionNode> perms = u.getNodes().stream()
                .filter(NodeType.PERMISSION::matches)
                .map(NodeType.PERMISSION::cast)
                //.map(PermissionNode::getPermission)
                .collect(Collectors.toSet());

        for (PermissionNode lpp : perms) {
            if (lpp.getPermission().equalsIgnoreCase(perm) && !lpp.getValue()) return false;
            else if (lpp.getPermission().equalsIgnoreCase(perm)) return true;
        }
        return false;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage(Component.text("Only players can use this command").color(NamedTextColor.RED));
            return true;
        }

        User u = main.lp.getUserManager().getUser(p.getUniqueId());

        if (u == null) {
            sender.sendMessage(Component.text("The permission system is not aware of your existence.").color(NamedTextColor.RED));
            return true;
        }

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("keepinv")) {
                if (!hasLPPermission(u, "essentials.keepinv")) {
                    u.data().add(Node.builder("essentials.keepinv").build());
                    u.data().add(Node.builder("essentials.keepxp").build());
                    main.lp.getUserManager().saveUser(u);
                    sender.sendMessage(Component.text("Enabled keep inventory").color(NamedTextColor.GREEN));
                } else if (hasLPPermission(u, "essentials.keepinv")) {
                    Set<PermissionNode> perms = u.getNodes().stream()
                            .filter(NodeType.PERMISSION::matches)
                            .map(NodeType.PERMISSION::cast)
                            .collect(Collectors.toSet());

                    for (PermissionNode perm : perms) {
                        System.out.println(perm.getPermission());
                        if (perm.getPermission().equalsIgnoreCase("essentials.keepinv") || perm.getPermission().equalsIgnoreCase("essentials.keepxp")) {
                            u.data().remove(perm);
                            u.data().add(perm.toBuilder().value(false).build());
                        }
                    }

                    sender.sendMessage(Component.text("Disabled keep inventory").color(NamedTextColor.GREEN));
                }
                return true;
            }
        }

        sender.sendMessage(Component.text("Incorrect usage.\nCommands:\n/toggle keepinv").color(NamedTextColor.RED));
        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return List.of("keepinv");
        }
        return List.of();
    }
}
