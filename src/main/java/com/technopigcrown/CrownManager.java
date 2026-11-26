package com.technopigcrown;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Equippable;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Pig;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Collection;
import java.util.regex.Pattern;

public final class CrownManager {

    private static final Pattern LEGACY_COLOR_PATTERN = Pattern.compile("(?i)[§&][0-9a-fk-orx]");
    private static final Key ASSET_CROWN_ONLY = Key.key("technopigcrown", "crown");
    private static final Key ASSET_CROWN_AND_CAPE = Key.key("technopigcrown", "crown_and_cape");

    private final TechnoPigCrownPlugin plugin;
    private final NamespacedKey originalVariantKey;
    private final NamespacedKey realSaddleKey;
    private final NamespacedKey managedSaddleTypeKey;
    private final NamespacedKey legacyOwnerKey;
    private final Registry<Pig.Variant> pigVariantRegistry;
    private final Pig.Variant technoVariant;

    private String targetName;
    private boolean capeOnSaddle;

    public CrownManager(TechnoPigCrownPlugin plugin) {
        this.plugin = plugin;
        this.originalVariantKey = new NamespacedKey(plugin, "original_variant");
        this.realSaddleKey = new NamespacedKey(plugin, "real_saddle");
        this.managedSaddleTypeKey = new NamespacedKey(plugin, "managed_saddle_type");
        this.legacyOwnerKey = new NamespacedKey(plugin, "owner_pig_uuid");
        this.pigVariantRegistry = RegistryAccess.registryAccess().getRegistry(RegistryKey.PIG_VARIANT);
        this.technoVariant = this.pigVariantRegistry.get(TechnoPigCrownBootstrap.VARIANT_TECHNO_KEY);

        if (this.technoVariant == null) {
            plugin.getLogger().severe("Custom pig variant was not registered during bootstrap!");
        }
        reloadSettings();
    }

    public void reloadSettings() {
        FileConfiguration cfg = plugin.getConfig();
        this.targetName = cfg.getString("target-name", "technoblade").trim();
        this.capeOnSaddle = cfg.getBoolean("cape-on-saddle", true);
    }

    public boolean isTechnobladePig(Entity entity) {
        if (!(entity instanceof Pig pig)) {
            return false;
        }
        if (!pig.isValid() || pig.isDead()) {
            return false;
        }
        Component customName = pig.customName();
        if (customName == null) {
            return false;
        }
        String plain = PlainTextComponentSerializer.plainText().serialize(customName);
        String cleaned = LEGACY_COLOR_PATTERN.matcher(plain).replaceAll("").trim();
        return cleaned.equalsIgnoreCase(this.targetName);
    }

    public boolean isCustomVariant(Pig.Variant variant) {
        return variant != null && (variant.equals(this.technoVariant)
                || "technopigcrown".equals(variant.key().namespace()));
    }

    public boolean hasRealSaddle(Pig pig) {
        PersistentDataContainer pdc = pig.getPersistentDataContainer();
        if (pdc.has(this.realSaddleKey, PersistentDataType.BYTE)) {
            Byte val = pdc.get(this.realSaddleKey, PersistentDataType.BYTE);
            return val != null && val == (byte) 1;
        }
        EntityEquipment eq = pig.getEquipment();
        if (eq == null) {
            return false;
        }
        ItemStack current = eq.getItem(EquipmentSlot.SADDLE);
        return !current.isEmpty() && !isManagedEquipmentItem(current);
    }

    public void setRealSaddle(Pig pig, boolean realSaddle) {
        pig.getPersistentDataContainer().set(
                this.realSaddleKey,
                PersistentDataType.BYTE,
                realSaddle ? (byte) 1 : (byte) 0
        );
    }

    public boolean isManagedEquipmentItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ItemMeta meta = stack.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(this.managedSaddleTypeKey, PersistentDataType.STRING);
    }

    private ItemStack createEquipmentItem(boolean realSaddle) {
        boolean showCape = realSaddle && this.capeOnSaddle;
        String typeTag = showCape ? "crown_and_cape" : (realSaddle ? "crown_saddled" : "crown_only");
        Key assetKey = showCape ? ASSET_CROWN_AND_CAPE : ASSET_CROWN_ONLY;

        ItemStack stack = new ItemStack(Material.SADDLE);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(this.managedSaddleTypeKey, PersistentDataType.STRING, typeTag);
            stack.setItemMeta(meta);
        }

        Equippable equippable = Equippable.equippable(EquipmentSlot.SADDLE)
                .assetId(assetKey)
                .canBeSheared(realSaddle)
                .equipOnInteract(false)
                .dispensable(false)
                .swappable(false)
                .build();
        stack.setData(DataComponentTypes.EQUIPPABLE, equippable);
        return stack;
    }

    public void refreshPig(Pig pig) {
        if (pig == null || !pig.isValid() || pig.isDead() || this.technoVariant == null) {
            return;
        }

        Pig.Variant current = pig.getVariant();
        PersistentDataContainer pdc = pig.getPersistentDataContainer();
        EntityEquipment eq = pig.getEquipment();
        if (eq == null) {
            return;
        }

        ItemStack currentSaddleItem = eq.getItem(EquipmentSlot.SADDLE);

        if (isTechnobladePig(pig)) {
            if (!isCustomVariant(current)) {
                pdc.set(this.originalVariantKey, PersistentDataType.STRING, current.key().asString());
            }
            if (!this.technoVariant.equals(current)) {
                pig.setVariant(this.technoVariant);
            }

            boolean realSaddle;
            if (!pdc.has(this.realSaddleKey, PersistentDataType.BYTE)) {
                // Primeira vez rastreando este porco
                realSaddle = !currentSaddleItem.isEmpty() && !isManagedEquipmentItem(currentSaddleItem);
                setRealSaddle(pig, realSaddle);
            } else {
                realSaddle = hasRealSaddle(pig);
                // Se tinha sela real e o slot ficou vazio (ex: jogador removeu com tesoura), atualiza para false
                if (realSaddle && currentSaddleItem.isEmpty()) {
                    realSaddle = false;
                    setRealSaddle(pig, false);
                } else if (!realSaddle && !currentSaddleItem.isEmpty() && !isManagedEquipmentItem(currentSaddleItem)) {
                    // Sela real foi colocada via dispenser/comando
                    realSaddle = true;
                    setRealSaddle(pig, true);
                }
            }

            String expectedTag = (realSaddle && this.capeOnSaddle)
                    ? "crown_and_cape"
                    : (realSaddle ? "crown_saddled" : "crown_only");

            String currentTag = null;
            if (!currentSaddleItem.isEmpty() && currentSaddleItem.getItemMeta() != null) {
                currentTag = currentSaddleItem.getItemMeta().getPersistentDataContainer()
                        .get(this.managedSaddleTypeKey, PersistentDataType.STRING);
            }

            if (!expectedTag.equals(currentTag)) {
                eq.setItem(EquipmentSlot.SADDLE, createEquipmentItem(realSaddle), true);
                eq.setDropChance(EquipmentSlot.SADDLE, 0.0f);
            }
        } else if (isCustomVariant(current) || pdc.has(this.realSaddleKey, PersistentDataType.BYTE)) {
            boolean hadRealSaddle = hasRealSaddle(pig);
            Pig.Variant restored = resolveOriginalVariant(pdc);
            pig.setVariant(restored);
            pdc.remove(this.originalVariantKey);
            pdc.remove(this.realSaddleKey);

            if (isManagedEquipmentItem(currentSaddleItem)) {
                if (hadRealSaddle) {
                    eq.setItem(EquipmentSlot.SADDLE, new ItemStack(Material.SADDLE), true);
                } else {
                    eq.setItem(EquipmentSlot.SADDLE, null, true);
                }
            }
        }
    }

    private Pig.Variant resolveOriginalVariant(PersistentDataContainer pdc) {
        String saved = pdc.get(this.originalVariantKey, PersistentDataType.STRING);
        if (saved != null && !saved.isBlank()) {
            try {
                Pig.Variant found = this.pigVariantRegistry.get(Key.key(saved));
                if (found != null && !isCustomVariant(found)) {
                    return found;
                }
            } catch (IllegalArgumentException ignored) {
                // fallback below
            }
        }
        return Pig.Variant.TEMPERATE;
    }

    public void scanLoadedWorlds() {
        for (World world : Bukkit.getWorlds()) {
            purgeLegacyDisplays(world.getEntitiesByClass(ItemDisplay.class));
            for (Pig pig : world.getEntitiesByClass(Pig.class)) {
                refreshPig(pig);
            }
        }
    }

    public void syncSaddlesInLoadedWorlds() {
        if (this.technoVariant == null) {
            return;
        }
        for (World world : Bukkit.getWorlds()) {
            for (Pig pig : world.getEntitiesByClass(Pig.class)) {
                if (isCustomVariant(pig.getVariant()) || isTechnobladePig(pig)) {
                    refreshPig(pig);
                }
            }
        }
    }

    public void purgeLegacyDisplays(Collection<? extends Entity> entities) {
        for (Entity entity : entities) {
            if (entity instanceof ItemDisplay display
                    && display.getPersistentDataContainer().has(this.legacyOwnerKey, PersistentDataType.STRING)) {
                display.remove();
            }
        }
    }
}
