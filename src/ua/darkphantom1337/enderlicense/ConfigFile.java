/*
 * @Author DarkPhantom1337
 * @Version 1.0.0
 */
package ua.darkphantom1337.enderlicense;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ConfigFile {

	private FileConfiguration filecfg;
	private Main plugin;
	private File file;
	private String filename;
	private String pluginname;

	public ConfigFile(Main plugin, String filename) {
		this.plugin = plugin;
		this.filename = filename;
		this.pluginname = plugin.getName();
		setupCfgFile();
		if (getCfgFile().isSet(pluginname))
			saveCfgFile();
		else
			firstFill();
	}

	private void setupCfgFile() {
		if (!plugin.getDataFolder().exists())
			plugin.getDataFolder().mkdir();
		file = new File(plugin.getDataFolder(), filename);
		if (!file.exists())
			try {
				file.createNewFile();
			} catch (IOException localIOException) {
				System.out.println("Error in creating file " + filename + "!");
			}
		filecfg = YamlConfiguration.loadConfiguration(file);
	}

	private FileConfiguration getCfgFile() {
		return filecfg;
	}

	public void saveCfgFile() {
		try {
			filecfg.save(file);
		} catch (IOException localIOException) {
			System.out.println("Error in saving file " + filename + "!");
		}
	}

	public void reloadCfgFile() {
		filecfg = YamlConfiguration.loadConfiguration(file);
	}

	private void firstFill() {
		getCfgFile().set(pluginname, " File: " + filename + " || Author: DarkPhantom1337");
		getCfgFile().set("EndWorldName", "the_end");
		getCfgFile().set("BarName", "Эндер дракон");
		getCfgFile().set("SpawnLocation", new Location(Bukkit.getWorld("spawn"), 0, 80, 0));
		getCfgFile().set("EnderLicense.Period", 1440);
		getCfgFile().set("EnderLicense.DefaultMaterial", "BOOK");
		getCfgFile().set("EnderLicense.DefaultName", "§aПропуск в §eЭНД");
		getCfgFile().set("EnderLicense.DefaultLore", Arrays.asList("", "§7Введите команду /enderlicense",
				"§7держа книгу в руке,", "§7чтобы активировать пропуск"));
		getCfgFile().set("EnderLicense.Item", getDefaultEnderLicenseItem());
		getCfgFile().set("EchTable.Item", getDefEcchTableItem());
		getCfgFile().set("EndLicenseMsg", "§aВаша лицензия истекла :-( Вы были телепортированы на спавн.");
		getCfgFile().set("EnchNetot", "§aИспользуйте специальный стол!");
		getCfgFile().set("LicenseOst", "§aЛицензия уже активирована. Срок действия до: %date%");

		getCfgFile().set("NotEndLicense", "§aУ вас нету лицензии на вход в ЭНД мир!");
		getCfgFile().set("DragonLive", "§aСпавн дракона невозможен так как в мире уже есть дракон!");
		getCfgFile().set("DragonSpawned", "§aДракон успешно заспавнен!");
		getCfgFile().set("EnchTablePlace", "§aНельзя ставить стол зачарований при живом драконе!");
		getCfgFile().set("NoPerm", "§aУ Вас нет права на использование этой команды.");
		getCfgFile().set("LicenseAction", "§aВы использовали лицензию! Теперь у вас есть доступ в ЭНД");
		getCfgFile().set("LicenseNoHand", "§aДля активации лицензии её нужно держать в руках!");
		getCfgFile().set("LicenseGive", "§aВам выдана лицензия!");
		getCfgFile().set("LicenseSet", "§aВы установили лицензию!");
		getCfgFile().set("LicenseSetError", "§aВ вашей руке нету предмета!");
		getCfgFile().set("SetSpawnLocation", "§aТочка спавна установлена");
		getCfgFile().set("Reloaded", "§aФайлы конфигураций успешно перезагружены!");
		getCfgFile().set("EnderCrystals.Amount", 0);
		saveCfgFile();
	}

	public String getStr(String path) {
		return getCfgFile().getString(path).replaceAll("&", "§");
	}

	public Location getSpawnLocation() {
		return getLocation("SpawnLocation");
	}

	public void setSpawnLocation(Location loc) {
		getCfgFile().set("SpawnLocation", loc);
		saveCfgFile();
	}

	public void addEnderCrystalSpawnLocation(Location loc) {
		addEnderCrystalAmount();
		getCfgFile().set("EnderCrystals.Locations." + getEnderCrystalAmount(), loc);
		saveCfgFile();
	}

	public void setEnderLicenseItem(ItemStack item) {
		getCfgFile().set("EnderLicense.Item", item);
		saveCfgFile();
	}

	public Integer getEnderCrystalAmount() {
		return getCfgFile().getInt("EnderCrystals.Amount");
	}

	public Integer getEnderLicensePeriod() {
		return getCfgFile().getInt("EnderLicense.Period");
	}

	public void addEnderCrystalAmount() {
		setEnderCrystalAmout(getEnderCrystalAmount() + 1);
	}

	public Location getLocation(String path) {
		return getCfgFile().getLocation(path);
	}

	public void setEnderCrystalAmout(Integer i) {
		getCfgFile().set("EnderCrystals.Amount", i);
		saveCfgFile();
	}

	public List<Location> getEnderCrystalLocations() {
		List<Location> spawn_locations = new ArrayList<Location>();
		for (int i = 1; i <= getEnderCrystalAmount(); i++)
			spawn_locations.add(getLocation("EnderCrystals.Locations." + i));
		return spawn_locations;
	}

	public void clearEnderCrystalSpawnLocations() {
		getCfgFile().set("EnderCrystals.Locations", null);
		saveCfgFile();
	}

	public ItemStack getEnderLicenseItem() {
		return getCfgFile().getItemStack("EnderLicense.Item");
	}

	public ItemStack getEnchTable() {
		return getCfgFile().getItemStack("EchTable.Item");
	}

	public ItemStack getDefaultEnderLicenseItem() {
		ItemStack item = new ItemStack(Material.valueOf(getStr("EnderLicense.DefaultMaterial")), 1);
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(getStr("EnderLicense.DefaultName"));
		meta.setLore(getCfgFile().getStringList("EnderLicense.DefaultLore"));
		item.setItemMeta(meta);
		return item;
	}

	public ItemStack getDefEcchTableItem() {
		ItemStack item = new ItemStack(Material.ENCHANTING_TABLE, 1);
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName("Чародейский стол");
		meta.setLore(Arrays.asList("EnderLicense"));
		item.setItemMeta(meta);
		return item;
	}
}
