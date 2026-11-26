package com.technopigcrown;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.EntityMountEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class PigListener implements Listener {

    private final TechnoPigCrownPlugin plugin;
    private final CrownManager crownManager;
    private final ResourcePackServer resourcePackServer;

    public PigListener(TechnoPigCrownPlugin plugin, CrownManager crownManager, ResourcePackServer resourcePackServer) {
        this.plugin = plugin;
        this.crownManager = crownManager;
        this.resourcePackServer = resourcePackServer;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Pig pig)) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack handItem = player.getInventory().getItem(event.getHand());
        Material handType = handItem != null ? handItem.getType() : Material.AIR;

        if (crownManager.isTechnobladePig(pig) && !crownManager.hasRealSaddle(pig)) {
            if (handType == Material.SADDLE && pig.isAdult()) {
                // Equipa a sela real (ativa a capa 3D do Technoblade e libera montar)
                event.setCancelled(true);
                if (player.getGameMode() != GameMode.CREATIVE && handItem != null) {
                    handItem.setAmount(handItem.getAmount() - 1);
                }
                crownManager.setRealSaddle(pig, true);
                crownManager.refreshPig(pig);
                pig.getWorld().playSound(pig.getLocation(), Sound.ENTITY_PIG_SADDLE, 0.5f, 1.0f);
                return;
            }

            boolean isAllowedInteraction = handType == Material.NAME_TAG
                    || handType == Material.CARROT
                    || handType == Material.POTATO
                    || handType == Material.BEETROOT
                    || handType == Material.LEAD;
            if (!isAllowedInteraction) {
                // Impede montar no porco quando ele so tem a coroa virtual (sem sela real)
                event.setCancelled(true);
                return;
            }
        }

        // Verifica no proximo tick apos a aplicacao da Name Tag, Sela ou Tesoura
        Bukkit.getScheduler().runTask(plugin, () -> crownManager.refreshPig(pig));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityMount(EntityMountEvent event) {
        if (event.getMount() instanceof Pig pig
                && event.getEntity() instanceof Player
                && crownManager.isTechnobladePig(pig)
                && !crownManager.hasRealSaddle(pig)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDropItem(EntityDropItemEvent event) {
        if (event.getEntity() instanceof Pig pig) {
            Item dropped = event.getItemDrop();
            if (crownManager.isManagedEquipmentItem(dropped.getItemStack())) {
                if (crownManager.hasRealSaddle(pig)) {
                    // Converte a sela removida com tesoura em uma sela vanilla limpa
                    dropped.setItemStack(new ItemStack(Material.SADDLE));
                    crownManager.setRealSaddle(pig, false);
                } else {
                    event.setCancelled(true);
                }
                Bukkit.getScheduler().runTask(plugin, () -> crownManager.refreshPig(pig));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Pig pig) {
            boolean hadRealSaddle = crownManager.hasRealSaddle(pig);
            boolean removedManaged = event.getDrops().removeIf(crownManager::isManagedEquipmentItem);
            if (removedManaged && hadRealSaddle) {
                event.getDrops().add(new ItemStack(Material.SADDLE));
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntitySpawn(EntitySpawnEvent event) {
        if (event.getEntity() instanceof Pig pig) {
            Bukkit.getScheduler().runTask(plugin, () -> crownManager.refreshPig(pig));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        List<Entity> entities = event.getEntities();
        crownManager.purgeLegacyDisplays(entities);
        for (Entity entity : entities) {
            if (entity instanceof Pig pig) {
                crownManager.refreshPig(pig);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                resourcePackServer.sendToPlayer(player);
            }
        }, 10L);
    }
}
