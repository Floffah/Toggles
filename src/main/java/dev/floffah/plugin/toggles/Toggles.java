package dev.floffah.plugin.toggles;

import dev.floffah.plugin.toggles.command.ToggleCommand;
import net.luckperms.api.LuckPerms;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class Toggles extends JavaPlugin {
    public LuckPerms lp;

    @Override
    public void onEnable() {
        RegisteredServiceProvider<LuckPerms> provider = getServer().getServicesManager().getRegistration(LuckPerms.class);
        if (provider == null) {
            getLogger().severe("Could not hook into LuckPerms. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        lp = provider.getProvider();

        ToggleCommand toggle = new ToggleCommand(this);
        PluginCommand toggleCommand = getCommand("toggle");

        if (toggleCommand == null) {
            getLogger().severe("Could not register command. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        toggleCommand.setExecutor(toggle);
        toggleCommand.setTabCompleter(toggle);

        getLogger().info("Enabled Toggles");
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
