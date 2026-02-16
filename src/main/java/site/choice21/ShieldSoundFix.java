// choice21.site

package site.choice21;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class ShieldSoundFix extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("ShieldSoundFix enabled");
    }

    @Override
    public void onDisable() {
        getLogger().info("ShieldSoundFix disabled");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        Player victim = (Player) event.getEntity();

        if (!victim.isBlocking()) {
            return;
        }

        ItemStack shield = null;
        ItemStack mainHand = victim.getInventory().getItemInMainHand();
        ItemStack offHand = victim.getInventory().getItemInOffHand();

        if (mainHand.getType() == Material.SHIELD) {
            shield = mainHand;
        } else if (offHand.getType() == Material.SHIELD) {
            shield = offHand;
        }

        if (shield == null) {
            return;
        }

        victim.playSound(victim.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1.0f, 1.0f);

        if (shield.getItemMeta() instanceof org.bukkit.inventory.meta.Damageable) {
            org.bukkit.inventory.meta.Damageable damageable = (org.bukkit.inventory.meta.Damageable) shield.getItemMeta();
            
            int currentDamage = damageable.getDamage();
            int maxDurability = shield.getType().getMaxDurability();
            
            damageable.setDamage(currentDamage + 1);
            shield.setItemMeta((org.bukkit.inventory.meta.ItemMeta) damageable);
            
            if (currentDamage + 1 >= maxDurability) {
                victim.playSound(victim.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0f, 1.0f);
                shield.setAmount(0);
            }
        }
    }
}
