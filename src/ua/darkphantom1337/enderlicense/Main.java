/*
 * @Author DarkPhantom1337
 * @Version 1.0.0
 */
package ua.darkphantom1337.enderlicense;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class Main extends JavaPlugin {

	public ConfigFile cfg;
	public DataFile data;
	public BossBar bar;
	double health = 0.0;
	double maxhealth = 0.0;
	boolean value;

	public void onEnable() {
		try {
			cfg = new ConfigFile(this, "config.yml");
			data = new DataFile(this, "player-data.yml");
			initiateBossBar();
			bar.setVisible(false);
			stars();
			Bukkit.getPluginManager().registerEvents(new Events(this), this);
			getCommand("enderlicense").setExecutor(new EnderLicenseCMD(this));
			Bukkit.getConsoleSender().sendMessage(
					"§a[§eEnderLicense§a] §f-> §aPlugin succesfully enabled! // by Darkphantom1337, 2020++");
		} catch (Exception e) {
			Bukkit.getConsoleSender()
					.sendMessage("§c[§eEnderLicense§c] §f-> §cError in enabling plugin! Plugin disabled!\nError:"
							+ e.getLocalizedMessage());
			this.setEnabled(false);
		}
	}

	public void onDisable() {
		Bukkit.getConsoleSender()
				.sendMessage("§c[§eEnderLicense§c] §f-> §cPlugin succesfully disabled! // by Darkphantom1337, 2020");
	}

	public void initiateBossBar() {
		bar = Bukkit.createBossBar(cfg.getStr("BarName"), BarColor.PINK, BarStyle.SOLID, BarFlag.CREATE_FOG,
				BarFlag.DARKEN_SKY, BarFlag.PLAY_BOSS_MUSIC);
	}

	public void stars() {
		Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {

			@SuppressWarnings("deprecation")
			@Override
			public void run() {
				value = false;
				World w = Bukkit.getWorld(cfg.getStr("EndWorldName"));
				if (w.getEnderDragonBattle() != null && w.getEnderDragonBattle().getBossBar().isVisible() == false) {
					Boolean issetdragon = false;
					for (Entity entity : w.getEntities()) {
						if (entity instanceof EnderDragon) {
							issetdragon = true;
							value = true;
							EnderDragon dragon = (EnderDragon) entity;
							health = dragon.getHealth();
							maxhealth = dragon.getMaxHealth();
							if (dragon.isDead()) {
								bar.setVisible(false);
							} else {
								bar.setVisible(true);
							}
						}
					}
					if (issetdragon == false)
						bar.setVisible(false);
					if (value) {
						for (Player player : Bukkit.getOnlinePlayers()) {
							if (player.getWorld().getName().equalsIgnoreCase(cfg.getStr("EndWorldName"))) {
								bar.addPlayer(player);
							} else {
								bar.removePlayer(player);
							}
						}
						bar.setProgress(health / maxhealth);
						if (bar.getProgress() == 0.0) {
							bar.removeAll();
						}
					}
				} else {
					bar.hide();
					bar.removeAll();
				}
			}
		}, 0, 1);
	}

	public void startLicenseEndHandler() {
		new BukkitRunnable() {

			@Override
			public void run() {
				for (Player p : Bukkit.getWorld(cfg.getStr("EndWorldName")).getEntitiesByClass(Player.class)) {

					if (data.isAllowEnd(p.getUniqueId()) == false) {
						p.teleport(cfg.getSpawnLocation());
						p.sendMessage(cfg.getStr("EndLicenseMsg"));
					}
				}
			}
		}.runTaskTimer(this, 10, 20 * 60);
	}

}
