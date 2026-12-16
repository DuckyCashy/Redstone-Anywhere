package xyz.duckycash.redstoneanywhere.commands;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.config.ConfigManager;
import xyz.duckycash.redstoneanywhere.items.ItemMenuListener;
import xyz.duckycash.redstoneanywhere.items.RedstoneItem;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;
import java.util.List;
public final class RedstoneCommand implements CommandExecutor {
 private static final List<String> COMPONENTS = List.of("dust","torch","repeater","comparator");
 private final RedStoneAnywhere plugin; private final ConfigManager messages; private final PlacementManager placements; private final RedstoneItem items; private final ItemMenuListener menu;
 public RedstoneCommand(RedStoneAnywhere plugin, ConfigManager messages, PlacementManager placements, ItemMenuListener menu) { this.plugin=plugin; this.messages=messages; this.placements=placements; this.menu=menu; this.items=new RedstoneItem(plugin); }
 @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
  if (args.length == 0 || args[0].equalsIgnoreCase("items")) {
   if (sender instanceof Player player) menu.open(player); else sender.sendMessage("This command can only be used by a player."); return true;
  }
  if (!sender.hasPermission("redstoneanywhere.admin")) { sender.sendMessage(messages.message("no-permission")); return true; }
  if (args.length == 1 && args[0].equalsIgnoreCase("reload")) { plugin.reloadPluginConfiguration(); sender.sendMessage(messages.message("reloaded")); return true; }
  if (args.length >= 2 && args[0].equalsIgnoreCase("give")) {
   String component=args[1].toLowerCase(); if (!COMPONENTS.contains(component)) { sender.sendMessage(messages.message("unknown-component")); return true; }
   Player target;
   if (args.length >= 3) { target=Bukkit.getPlayerExact(args[2]); if (target==null) { sender.sendMessage("§cThat player is not online."); return true; } }
   else if (sender instanceof Player player) target=player; else { sender.sendMessage("§cUsage: /rsa give <component> <player> [amount]"); return true; }
   int amount=1; if (args.length >= 4) { try { amount=Integer.parseInt(args[3]); } catch (NumberFormatException ex) { sender.sendMessage("§cInvalid amount."); return true; } if (amount<1 || amount>64) { sender.sendMessage("§cAmount must be 1-64."); return true; } }
   ItemStackGive(target, component, amount); sender.sendMessage("§aGave "+amount+" "+component+" component(s) to "+target.getName()+"."); return true;
  }
  if (args.length == 2 && args[0].equalsIgnoreCase("delay")) {
   if (!(sender instanceof Player player)) { sender.sendMessage(messages.message("player-only")); return true; }
   int delay; try { delay=Integer.parseInt(args[1]); } catch (NumberFormatException ex) { sender.sendMessage(messages.message("invalid-delay")); return true; }
   if (delay<1 || delay>4) { sender.sendMessage(messages.message("invalid-delay")); return true; }
   PlacementData found=findTarget(player,"repeater"); if(found==null){sender.sendMessage(messages.message("no-repeater"));return true;}
   placements.update(found.withDelay(delay)); sender.sendMessage(messages.message("delay-set").replace("%delay%",Integer.toString(delay))); return true;
  }
  if (args.length == 1 && args[0].equalsIgnoreCase("mode")) {
   if (!(sender instanceof Player player)) { sender.sendMessage(messages.message("player-only")); return true; }
   PlacementData found=findTarget(player,"comparator"); if(found==null){sender.sendMessage(messages.message("no-comparator"));return true;}
   PlacementData updated=found.withSubtractMode(!found.subtractMode()); placements.update(updated);
   sender.sendMessage(messages.message("mode-set").replace("%mode%",updated.subtractMode()?"SUBTRACT":"COMPARE")); return true;
  }
  sender.sendMessage("§eUsage: /rsa items | /rsa give <component> [player] [amount] | /rsa reload | /rsa delay <1-4> | /rsa mode"); return true;
 }
 private void ItemStackGive(Player player,String component,int amount) {
  org.bukkit.inventory.ItemStack stack=items.create(component); stack.setAmount(amount);
  player.getInventory().addItem(stack).values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(),left));
 }
 private PlacementData findTarget(Player player,String component) {
  Block target=player.getTargetBlockExact(6); if(target==null)return null;
  return placements.getAll().stream().filter(p->p.worldId().equals(player.getWorld().getUID()) && p.x()==target.getX() && p.y()==target.getY() && p.z()==target.getZ() && p.component().equals(component)).findFirst().orElse(null);
 }
}
