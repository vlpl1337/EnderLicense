/*
 * @Author DarkPhantom1337
 * @Version 1.0.0
 */
package ua.darkphantom1337.enderlicense;

import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class DataFile {

	private FileConfiguration datafileconf;
	private Main plugin;
	private File file;
	private String filename;
	private String pluginname;

	public DataFile(Main plugin, String filename) {
		this.plugin = plugin;
		this.filename = filename;
		this.pluginname = plugin.getName();
		setupDataFile();
		if (getDataFile().isSet(pluginname))
			saveDataFile();
		else
			firstFill();
	}

	private void setupDataFile() {
		if (!plugin.getDataFolder().exists()) {
			plugin.getDataFolder().mkdir();
		}
		file = new File(plugin.getDataFolder(), filename);
		if (!file.exists()) {
			try {
				file.createNewFile();
			} catch (IOException localIOException) {
			}
		}
		new YamlConfiguration();
		datafileconf = YamlConfiguration.loadConfiguration(file);
	}

	public FileConfiguration getDataFile() {
		return datafileconf;
	}

	public void saveDataFile() {
		try {
			datafileconf.save(file);
		} catch (IOException localIOException) {
		}
	}

	public void reloadDataFile() {
		new YamlConfiguration();
		datafileconf = YamlConfiguration.loadConfiguration(file);
	}

	public void firstFill() {
		getDataFile().set(pluginname, " File: " + filename + " || Author: DarkPhantom1337");
		saveDataFile();
	}

	public Boolean isSet(UUID id) {
		return getDataFile().isSet(id + ".AllowEnd");
	}

	public Boolean isAllowEnd(UUID id) {
		return getDataFile().getBoolean(id + ".AllowEnd");
	}

	public Long getAllowEndDate(UUID id) {
		try {
			Long cfgvalue = getDataFile().getLong(id + ".EndDate");
			return cfgvalue;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public void setAllowEnd(UUID id, Boolean value) {
		getDataFile().set(id + ".AllowEnd", value);
		saveDataFile();
	}

	public void setAllowEndDate(UUID id, Date enddate) {
		//getDataFile().set(id + ".EndDate", new SimpleDateFormat("dd/MM/YYYY HH:mm:ss").format(enddate));
		getDataFile().set(id + ".EndDate", enddate.getTime());
		saveDataFile();
	}

}
