package ua.darkphantom1337.enderlicense;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class Events implements Listener {

	private Main plugin;

	public Events(Main plugin) {
		this.plugin = plugin;
	}

	public List<UUID> sended = new ArrayList<UUID>();

	@EventHandler
	public void onTeleport(PlayerTeleportEvent e) {
		Location loc = e.getTo();
		UUID id = e.getPlayer().getUniqueId();
		if (!e.getPlayer().hasPermission("enderlicense.bypass")) {
			if (loc.getWorld().getName().equals(plugin.cfg.getStr("EndWorldName"))) {
				checkForLicense(e.getPlayer(), id);
				if (plugin.data.isAllowEnd(id) == false) {
					e.setCancelled(true);
					if (sended.contains(id) == false) {
						sended.add(id);
						e.getPlayer().sendMessage(plugin.cfg.getStr("NotEndLicense"));
						new BukkitRunnable() {

							@Override
							public void run() {
								sended.remove(id);
								this.cancel();
							}
						}.runTaskLater(plugin, 20);
						return;
					}
				}
			}
		}
	}

	@EventHandler
	public void onChangeWorld(PlayerChangedWorldEvent e) {
		Location loc = e.getPlayer().getLocation();
		UUID id = e.getPlayer().getUniqueId();
		if (!e.getPlayer().hasPermission("enderlicense.bypass")) {
			if (loc.getWorld().getName().equals(plugin.cfg.getStr("EndWorldName"))) {
				checkForLicense(e.getPlayer(), id);
			}
		}
	}

	@EventHandler
	public void onPortalTeleport(PlayerPortalEvent e) {
		Location loc = e.getTo();
		UUID id = e.getPlayer().getUniqueId();
		if (!e.getPlayer().hasPermission("enderlicense.bypass")) {
			if (loc.getWorld().getName().equals(plugin.cfg.getStr("EndWorldName"))) {
				checkForLicense(e.getPlayer(), id);
				if (plugin.data.isAllowEnd(id) == false) {
					e.setCancelled(true);
					if (sended.contains(id) == false) {
						sended.add(id);
						e.getPlayer().sendMessage(plugin.cfg.getStr("NotEndLicense"));
						new BukkitRunnable() {

							@Override
							public void run() {
								sended.remove(id);
								this.cancel();
							}
						}.runTaskLater(plugin, 20);
						return;
					}
				}
			}
		}
	}

	@EventHandler
	public void onInteract(PlayerInteractEvent e) {
		UUID id = e.getPlayer().getUniqueId();
		Location loc = e.getPlayer().getLocation();
		Player p = e.getPlayer();
		if (loc.getWorld().getName().equals(plugin.cfg.getStr("EndWorldName"))) {
			if (!p.hasPermission("enderlicense.bypass")) {
				checkForLicense(e.getPlayer(), id);
				if (plugin.data.isAllowEnd(id) == false) {
					e.setCancelled(true);
					return;
				}
			}
			if (e.getAction().equals(Action.RIGHT_CLICK_BLOCK) && p.getInventory().getItemInMainHand() != null
					&& p.getInventory().getItemInMainHand().getType().equals(Material.ENCHANTING_TABLE)) {
				if (p.getInventory().getItemInMainHand().isSimilar(plugin.cfg.getEnchTable()) == false) {
					e.setCancelled(true);
					e.getPlayer().sendMessage(plugin.cfg.getStr("EnchNetot"));
				}
			}
			if (e.getAction().equals(Action.LEFT_CLICK_BLOCK) && e.getClickedBlock() != null
					&& e.getClickedBlock().getType().equals(Material.ENCHANTING_TABLE)
					&& p.getInventory().getItemInMainHand() != null
					&& p.getInventory().getItemInMainHand().getType().equals(Material.DIAMOND)) {
				if (isDragonLive() == false) {
					ItemStack item = p.getInventory().getItemInMainHand();
					if (item.getAmount() == 1)
						p.getInventory().setItemInMainHand(new ItemStack(Material.AIR, 1));
					else if (item.getAmount() > 1) {
						item.setAmount(item.getAmount() - 1);
						p.getInventory().setItemInMainHand(item);
					}
					e.getClickedBlock().setType(Material.AIR);
					Location spawnloc = e.getClickedBlock().getLocation();
					for (int i = 1; i <= 15; i++)
						spawnloc.getWorld().strikeLightningEffect(spawnloc);
					spawnloc.setY(150);
					if (spawnDragon(p, spawnloc))
						p.sendMessage(plugin.cfg.getStr("DragonSpawned"));
					return;
				} else {
					p.sendMessage(plugin.cfg.getStr("DragonLive"));
					return;
				}
			}
		}
	}

	@EventHandler
	public void onBlockPlace(BlockPlaceEvent e) {
		if (e.getBlock().getLocation().getWorld().getName().equals(plugin.cfg.getStr("EndWorldName"))
				&& e.getBlock().getType().equals(Material.ENCHANTING_TABLE) && isDragonLive() == true) {
			e.setCancelled(true);
			e.getPlayer().sendMessage(plugin.cfg.getStr("EnchTablePlace"));
		}
	}

	@EventHandler
	public void onEntityDeath(EntityDeathEvent e) {
		if (e.getEntity().getLocation().getWorld().getName().equals(plugin.cfg.getStr("EndWorldName"))) {
			if (e.getEntityType().equals(EntityType.ENDER_CRYSTAL)) {
				plugin.cfg.addEnderCrystalSpawnLocation(e.getEntity().getLocation());
			}
			if (e.getEntityType().equals(EntityType.ENDER_DRAGON)) {
				plugin.bar.setVisible(false);
			}
		}
	}

	@EventHandler
	public void onEntityExplode(EntityExplodeEvent e) {
		if (e.getEntity().getLocation().getWorld().getName().equals(plugin.cfg.getStr("EndWorldName"))) {
			if (e.getEntityType().equals(EntityType.ENDER_CRYSTAL)) {
				plugin.cfg.addEnderCrystalSpawnLocation(e.getEntity().getLocation());
			}
		}
	}

	public void checkForLicense(Player p, UUID id) {
		if (plugin.data.isSet(id)) {
			if (plugin.data.isAllowEnd(id)) {
				Long time = new Date().getTime();
				if (plugin.data.getAllowEndDate(id) < time) {
					plugin.data.setAllowEnd(id, false);
					if (!p.hasPermission("enderlicense.bypass")) {
						if (p.getLocation().getWorld().getName().equals(plugin.cfg.getStr("EndWorldName"))) {
							p.teleport(plugin.cfg.getSpawnLocation());
							p.sendMessage(plugin.cfg.getStr("EndLicenseMsg"));
							return;
						}
					}
				}
			}
		} else {
			plugin.data.setAllowEnd(id, false);
			plugin.data.setAllowEndDate(id, new Date());
		}
	}

	public Boolean isDragonLive() {
		for (Entity e : Bukkit.getWorld(plugin.cfg.getStr("EndWorldName")).getEntities())
			if (e.getType().equals(EntityType.ENDER_DRAGON))
				return true;
		return false;
	}

	public Boolean spawnDragon(Player initiator, Location spawnloc) {
		if (isDragonLive() == false) {
			for (Location loc : plugin.cfg.getEnderCrystalLocations()) {
				if (loc != null)
					spawnloc.getWorld().spawn(loc, EnderCrystal.class);
			}
			plugin.cfg.setEnderCrystalAmout(0);
			plugin.cfg.clearEnderCrystalSpawnLocations();
			LivingEntity ent = null;
			try {
				Entity ent1 = spawnloc.getWorld().spawnEntity(spawnloc, EntityType.ENDER_DRAGON);
				if (ent1 instanceof LivingEntity) {
					ent = (LivingEntity) ent1;
					ent.setAI(true);
					EnderDragon dragon = (EnderDragon) ent;
					dragon.setPhase(EnderDragon.Phase.CIRCLING);
					plugin.bar.setVisible(true);
					return true;
				}
			} catch (Exception e) {
				return false;
			}

		}
		return false;
	}

}
