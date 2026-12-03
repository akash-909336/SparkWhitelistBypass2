package com.example.sparkbypass;

import com.pavitraxd.sparklogin.SparkLoginPlugin;
import com.pavitraxd.sparklogin.database.model.Account;
import io.papermc.paper.connection.PlayerConfigurationConnection;
import io.papermc.paper.event.connection.configuration.AsyncPlayerConnectionConfigureEvent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.InetSocketAddress;
import java.util.UUID;

public class Main extends JavaPlugin implements Listener {

    private SparkLoginPlugin spark;

    @Override
    public void onEnable() {
        spark = (SparkLoginPlugin) getServer().getPluginManager().getPlugin("SparkLogin");
        if (spark == null) {
            getLogger().severe("SparkLogin nahi mila, plugin disable ho raha hai.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onConfigure(AsyncPlayerConnectionConfigureEvent event) {
        try {
            PlayerConfigurationConnection conn = event.getConnection();
            if (conn == null || conn.getProfile() == null) return;

            UUID uuid = conn.getProfile().getId();
            if (uuid == null) return;

            if (!Bukkit.getOfflinePlayer(uuid).isWhitelisted()) return;

            Account account = spark.getAccountDAO().getAccount(uuid).join();
            if (account == null) return;
            if (account.isRequiresRegistration()) return;

            String ip = resolveIp(conn);
            spark.getAccountDAO().updateLastLogin(uuid, System.currentTimeMillis(), ip);

            spark.getSessionManager().createSession(uuid).join();

        } catch (Exception ex) {
            getLogger().warning("Bypass fail hua: " + ex.getMessage());
        }
    }

    private String resolveIp(PlayerConfigurationConnection conn) {
        try {
            InetSocketAddress a = conn.getClientAddress();
            if (a != null && a.getAddress() != null) return a.getAddress().getHostAddress();
        } catch (Exception ignored) {}
        return null;
    }
}
