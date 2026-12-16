package xyz.duckycash.redstoneanywhere.commands;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import java.util.List;
public final class CommandTabCompleter implements TabCompleter {
 @Override public List<String> onTabComplete(CommandSender sender,Command command,String alias,String[] args) {
  if(args.length==1)return List.of("items","give","reload","delay","mode");
  if(args.length==2 && args[0].equalsIgnoreCase("give"))return List.of("dust","torch","repeater","comparator");
  if(args.length==3 && args[0].equalsIgnoreCase("give"))return Bukkit.getOnlinePlayers().stream().map(p->p.getName()).toList();
  if(args.length==4 && args[0].equalsIgnoreCase("give"))return List.of("1","8","16","32","64");
  if(args.length==2 && args[0].equalsIgnoreCase("delay"))return List.of("1","2","3","4");
  return List.of();
 }
}
