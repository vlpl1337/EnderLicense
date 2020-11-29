package ua.darkphantom1337.enderlicense;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class EnderLicenseCMD implements CommandExecutor {

	private Main plugin;

	public EnderLicenseCMD(Main plugin) {
		this.plugin = plugin;
	}

	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		if (args.length == 0 && sender instanceof Player) {
			if (sender.hasPermission("enderlicense.use")) {
				Player p = (Player) sender;
				if (!plugin.data.isAllowEnd(p.getUniqueId())) {
					if (p.getInventory().getItemInMainHand() != null
							&& p.getInventory().getItemInMainHand().isSimilar(plugin.cfg.getEnderLicenseItem())) {
						ItemStack item = p.getInventory().getItemInMainHand();
						if (item.getAmount() == 1)
							p.getInventory().setItemInMainHand(new ItemStack(Material.AIR, 1));
						else if (item.getAmount() > 1) {
							item.setAmount(item.getAmount() - 1);
							p.getInventory().setItemInMainHand(item);
						}
						plugin.data.setAllowEnd(p.getUniqueId(), true);
						Date enddate = new Date();
						enddate.setTime(enddate.getTime() + (long) plugin.cfg.getEnderLicensePeriod() * 60000);
						plugin.data.setAllowEndDate(p.getUniqueId(), enddate);
						p.getInventory().addItem(plugin.cfg.getEnchTable());
						p.sendMessage(plugin.cfg.getStr("LicenseAction"));
						return true;
					} else {
						sender.sendMessage(plugin.cfg.getStr("LicenseNoHand"));
						return false;
					}
				} else {
					Long end_date_time =plugin.data.getAllowEndDate(p.getUniqueId());
					Date end_date = new Date();
					end_date.setTime(end_date_time);
					String parsed_date = new SimpleDateFormat("dd/MM/YYYY HH:mm:ss").format(end_date);
					String all_msg = plugin.cfg.getStr("LicenseOst").replaceAll("%date%", parsed_date);
					p.sendMessage(all_msg);
					return true;
				}
			} else {
				sender.sendMessage(plugin.cfg.getStr("NoPerm"));
				return false;
			}
		}
		if (args.length == 1 && sender instanceof Player) {
			if (sender.hasPermission("enderlicense.admin")) {
				Player p = (Player) sender;
				if (args[0].equals("get")) {
					p.getInventory().addItem(plugin.cfg.getEnderLicenseItem());
					p.sendMessage(plugin.cfg.getStr("LicenseGive"));
					return true;
				}
				if (args[0].equals("set")) {
					if (p.getInventory().getItemInMainHand() != null
							&& p.getInventory().getItemInMainHand().getType() != Material.AIR) {
						plugin.cfg.setEnderLicenseItem(p.getInventory().getItemInMainHand());
						p.sendMessage(plugin.cfg.getStr("LicenseSet"));
						return true;
					} else {
						p.sendMessage(plugin.cfg.getStr("LicenseSetError"));
						return false;
					}
				}
				if (args[0].equals("setdefault")) {
					plugin.cfg.setEnderLicenseItem(plugin.cfg.getDefaultEnderLicenseItem());
					p.sendMessage(plugin.cfg.getStr("LicenseSet"));
					return true;
				}
				if (args[0].equals("setspawn")) {
					plugin.cfg.setSpawnLocation(p.getLocation());
					p.sendMessage(plugin.cfg.getStr("SetSpawnLocation"));
					return true;
				}
				if (args[0].equals("reload")) {
					plugin.cfg.reloadCfgFile();
					plugin.data.reloadDataFile();
					plugin.initiateBossBar();
					p.sendMessage(plugin.cfg.getStr("Reloaded"));
					return true;
				}
			} else {
				sender.sendMessage(plugin.cfg.getStr("NoPerm"));
				return false;
			}
		}
		if (args.length == 1 && sender.hasPermission("enderlicense.admin")) {
			if (args[0].equals("reload")) {
				plugin.cfg.reloadCfgFile();
				plugin.data.reloadDataFile();
				sender.sendMessage(plugin.cfg.getStr("Reloaded"));
				return true;
			}
		}

		return false;
	}

}
