package net.bestemor.villagermarket.utils;

import me.isaac.customItems.CustomItems;
import me.isaac.customItems.item.CustomItem;
import me.isaac.customItems.item.ItemTemplate;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class CustomItemsSync {

    public static ItemStack refreshShopTemplateItem(ItemStack storedItem) {
        if (storedItem == null || storedItem.getType().isAir())
            return storedItem;

        Plugin plugin = Bukkit.getPluginManager().getPlugin("CustomItems");
        if (!(plugin instanceof CustomItems customItems) || !plugin.isEnabled())
            return storedItem;

        ItemMeta meta = storedItem.getItemMeta();
        if (meta == null)
            return storedItem;

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        NamespacedKey placeholderKey = customItems.keys.customItemPlaceholderKey;
        NamespacedKey droppedReasonKey = customItems.keys.droppedForReasonKey;

        String templateId = pdc.get(placeholderKey, PersistentDataType.STRING);

        // Fallback: if an admin placed an actual CustomItem in the shop instead of a template placeholder,
        // read its template identifier so it still auto-updates to the latest template preview!
        if (templateId == null && customItems.isCustomItem(storedItem)) {
            try {
                CustomItem existing = new CustomItem(customItems, storedItem);
                templateId = existing.getTemplate().getIdentifier();
            } catch (Exception ignored) {
                return storedItem;
            }
        }

        if (templateId == null)
            return storedItem;

        ItemTemplate template = customItems.getItemTemplate(templateId);
        if (template == null)
            return storedItem;

        String reason = pdc.getOrDefault(droppedReasonKey, PersistentDataType.STRING, "Shop");
        ItemStack updated = template.buildTemplateItem(customItems, reason);
        updated.setAmount(storedItem.getAmount());
        return updated;
    }
}
