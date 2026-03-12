package com.howlstudio.deathmessages;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.nio.file.*; import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class DeathMessageManager {
    private final Path dataDir;
    private final List<String> killMessages=new ArrayList<>();
    private final Map<UUID,Integer> streaks=new ConcurrentHashMap<>();
    private final Random rand=new Random();
    public DeathMessageManager(Path d){
        this.dataDir=d;try{Files.createDirectories(d);}catch(Exception e){}
        loadDefaults();load();
    }
    private void loadDefaults(){
        killMessages.add("§c{victim}§r was slain by §6{killer}§r");
        killMessages.add("§6{killer}§r obliterated §c{victim}§r");
        killMessages.add("§c{victim}§r didn't stand a chance against §6{killer}§r");
        killMessages.add("§6{killer}§r just ended §c{victim}§r's run");
        killMessages.add("§c{victim}§r was sent to respawn by §6{killer}§r");
        killMessages.add("§6{killer}§r: 1 — §c{victim}§r: 0");
    }
    public int getMessageCount(){return killMessages.size();}
    public void onKill(String killer,String victim,UUID killerUuid){
        int streak=streaks.merge(killerUuid,1,Integer::sum);
        String tmpl=killMessages.get(rand.nextInt(killMessages.size()));
        String msg=tmpl.replace("{killer}",killer).replace("{victim}",victim);
        broadcast(msg);
        if(streak==5)broadcast("§5★ §6"+killer+"§r is on a §55-kill streak§r! ★");
        else if(streak==10)broadcast("§5★★ §6"+killer+"§r has a §5RAMPAGE (10 kills)§r! ★★");
        else if(streak%10==0&&streak>10)broadcast("§5☠ §6"+killer+"§r is UNSTOPPABLE ("+streak+" kills) §5☠");
    }
    public void onDeath(UUID uid){streaks.remove(uid);}
    private void broadcast(String msg){try{for(PlayerRef p:Universe.get().getPlayers())p.sendMessage(Message.raw(msg));}catch(Exception e){}System.out.println("[DeathMsg] "+msg);}
    public void save(){try{Files.writeString(dataDir.resolve("messages.txt"),String.join("\n",killMessages));}catch(Exception e){}}
    private void load(){try{Path f=dataDir.resolve("messages.txt");if(!Files.exists(f))return;List<String> lines=Files.readAllLines(f);if(!lines.isEmpty()){killMessages.clear();killMessages.addAll(lines);}}catch(Exception e){}}
    public AbstractPlayerCommand getKillsCommand(){
        return new AbstractPlayerCommand("killstreak","View your current kill streak. /killstreak"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                int s=streaks.getOrDefault(playerRef.getUuid(),0);
                playerRef.sendMessage(Message.raw("[DeathMsg] Current streak: §6"+s+" kills§r"));
            }
        };
    }
}
