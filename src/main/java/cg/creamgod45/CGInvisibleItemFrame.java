package cg.creamgod45;

import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 隱形物品展示框（Folia 26.3 版）。
 *
 * <p>Folia 重點：不使用 BukkitScheduler（Folia 上會直接丟例外）；
 * 延遲訊息用 GlobalRegionScheduler，網路更新檢查用 AsyncScheduler，
 * 展示框互動都在事件所在的區域執行緒上處理。</p>
 */
public final class CGInvisibleItemFrame extends JavaPlugin {
    public static JavaPlugin instance;
    public static CGInvisibleItemFrame THIS;
    public static volatile boolean plotsquared = false;
    public static FileConfiguration fileconfig;

    private Metrics metrics;

    public static CGInvisibleItemFrame getInstance() {
        return THIS;
    }

    private static ConsoleCommandSender console() {
        return Bukkit.getConsoleSender();
    }

    @Override
    public void onLoad() {
        instance = this;
        THIS = this;
        // version.txt 用 "132" 這種數字版本，跟 plugin.yml 的 1.3.2 對應
        int code = UpdateNotes.versionCode(getPluginMeta().getVersion());
        if (code > 0) {
            ConfigReader.version = String.valueOf(code);
        }
        fileconfig = getConfig();
        if (!Files.exists(configPath())) {
            console().sendMessage(ConfigReader.on_load);
            saveDefaultConfig();
            reloadConfig();
            fileconfig = getConfig();
        }
        ConfigReader.load();
        updateConfig();
    }

    @Override
    public void onEnable() {
        instance = this;
        THIS = this;

        if (getServer().getPluginManager().getPlugin("InvisibleItemFrame") != null) {
            console().sendMessage(ConfigReader.on_dectect_conflict);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        fileconfig = getConfig();
        ConfigReader.load();

        console().sendMessage(ConfigReader.on_dectect_plotsquared);
        PlotLookup plots = null;
        if (getServer().getPluginManager().isPluginEnabled("PlotSquared")) {
            plots = new PlotSquaredHook();
            plotsquared = true;
            PlotLookup hook = plots;
            Bukkit.getGlobalRegionScheduler().runDelayed(this, task -> {
                console().sendMessage(ConfigReader.on_dectect_plotsquared_done);
                console().sendMessage(Colors.translate(ConfigReader.Prefix + "&2PlotSquared Version&r&2:[" + hook.version() + "]"));
            }, 20L);
        } else {
            plotsquared = false;
            console().sendMessage(ConfigReader.on_dectect_plotsquared_noinstall);
        }

        getServer().getPluginManager().registerEvents(
                new ItemFrameListener(ConfigReader.accessSettings(plotsquared), plots), this);
        console().sendMessage(ConfigReader.on_enable);

        metrics = new Metrics(this, 12701);
        UpdateChecker.checkAsync(this);
    }

    @Override
    public void onDisable() {
        if (metrics != null) {
            metrics.shutdown();
            metrics = null;
        }
        Bukkit.getGlobalRegionScheduler().cancelTasks(this);
        Bukkit.getAsyncScheduler().cancelTasks(this);
        console().sendMessage(ConfigReader.on_disable);
        if (!ConfigReader.using_custom_message) {
            console().sendMessage(Colors.translate(ConfigReader.Prefix + "&b&l謝謝你使用我的插件 :)"));
        } else {
            console().sendMessage(Colors.translate(ConfigReader.Prefix + "&b&lThank you for using my plugin :)"));
        }
    }

    private Path configPath() {
        return getDataFolder().toPath().resolve("config.yml");
    }

    /**
     * 設定檔升級（行為與舊版相同）：
     * update_config 為 true，或還沒有 config.lock 時，先把 config.yml 備份到 backups/，再換成新版預設檔並建立 config.lock；
     * 否則（已鎖定）不動設定檔。
     */
    public void updateConfig() {
        Path dir = getDataFolder().toPath();
        Path config = configPath();
        Path backups = dir.resolve("backups");
        Path lock = dir.resolve("config.lock");
        try {
            Files.createDirectories(backups);
            if (!ConfigReader.update_config && Files.exists(lock)) {
                console().sendMessage(ConfigReader.file_config_locked);
                return;
            }
            String timeStamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());
            String backupName = "config_bak_" + timeStamp + ".yml";
            if (Files.exists(config)) {
                Files.copy(config, backups.resolve(backupName));
                console().sendMessage(ConfigReader.file_configbak_copyed + backupName);
                Files.delete(config);
                console().sendMessage(ConfigReader.file_config_deleted);
            }
            saveDefaultConfig();
            reloadConfig();
            fileconfig = getConfig();
            ConfigReader.load();
            console().sendMessage(ConfigReader.on_load);
            if (Files.notExists(lock)) {
                Files.createFile(lock);
                console().sendMessage(ConfigReader.file_config_lock);
            }
        } catch (IOException e) {
            console().sendMessage(ConfigReader.file_io_error);
            getLogger().warning("config.yml 更新失敗: " + e);
        }
    }
}
