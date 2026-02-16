// choice21.site

package site.choice21;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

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

        ShieldInHand shieldInHand = getShieldInHand(victim);
        if (shieldInHand == null) {
            return;
        }

        if (!isBlockedByShield(victim, event.getDamager(), event.getFinalDamage())) {
            return;
        }

        World world = victim.getWorld();
        world.playSound(victim.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1.0f, 1.0f);
        damageShieldByOne(victim, shieldInHand);

        if (isAxeAttack(event.getDamager())) {
            getServer().getScheduler().runTask(this, () -> {
                if (!victim.isOnline()) {
                    return;
                }
                if (victim.hasCooldown(Material.SHIELD)) {
                    victim.getWorld().playSound(victim.getLocation(), Sound.ITEM_SHIELD_BREAK, 1.0f, 1.0f);
                }
            });
        }
    }

    private static ShieldInHand getShieldInHand(Player player) {
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if (mainHand.getType() == Material.SHIELD) {
            return new ShieldInHand(true, mainHand);
        }
        ItemStack offHand = player.getInventory().getItemInOffHand();
        if (offHand.getType() == Material.SHIELD) {
            return new ShieldInHand(false, offHand);
        }
        return null;
    }

    private static boolean isBlockedByShield(Player victim, Entity damager, double finalDamage) {
        if (finalDamage > 0.0) {
            return false;
        }
        Vector victimFacing = victim.getLocation().getDirection();
        victimFacing.setY(0);
        if (victimFacing.lengthSquared() == 0) {
            return true;
        }
        victimFacing.normalize();

        Vector toDamager = damager.getLocation().toVector().subtract(victim.getLocation().toVector());
        toDamager.setY(0);
        if (toDamager.lengthSquared() == 0) {
            return true;
        }
        toDamager.normalize();

        return victimFacing.dot(toDamager) > 0.0;
    }

    private static void damageShieldByOne(Player victim, ShieldInHand shieldInHand) {
        ItemStack shield = shieldInHand.stack();
        if (!(shield.getItemMeta() instanceof Damageable meta)) {
            return;
        }
        if (meta.isUnbreakable()) {
            return;
        }

        int maxDurability = shield.getType().getMaxDurability();
        int newDamage = meta.getDamage() + 1;
        meta.setDamage(newDamage);
        shield.setItemMeta(meta);

        if (newDamage >= maxDurability) {
            victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0f, 1.0f);
            if (shieldInHand.isMainHand()) {
                victim.getInventory().setItemInMainHand(null);
            } else {
                victim.getInventory().setItemInOffHand(null);
            }
        } else {
            if (shieldInHand.isMainHand()) {
                victim.getInventory().setItemInMainHand(shield);
            } else {
                victim.getInventory().setItemInOffHand(shield);
            }
        }
    }

    private static boolean isAxeAttack(Entity damager) {
        if (!(damager instanceof Player attacker)) {
            return false;
        }
        return isAxeMaterial(attacker.getInventory().getItemInMainHand().getType());
    }

    private static boolean isAxeMaterial(Material material) {
        return material.name().endsWith("_AXE");
    }

    private record ShieldInHand(boolean isMainHand, ItemStack stack) {}
}
