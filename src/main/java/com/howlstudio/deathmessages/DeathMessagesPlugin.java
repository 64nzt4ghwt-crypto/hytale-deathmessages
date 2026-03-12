package com.howlstudio.deathmessages;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
/** DeathMessages — Custom server-wide death announcements with configurable messages and kill streaks. */
public final class DeathMessagesPlugin extends JavaPlugin {
    private DeathMessageManager mgr;
    public DeathMessagesPlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        System.out.println("[DeathMsg] Loading...");
        mgr=new DeathMessageManager(getDataDirectory());
        CommandManager.get().register(mgr.getKillsCommand());
        System.out.println("[DeathMsg] Ready. "+mgr.getMessageCount()+" messages loaded.");
    }
    @Override protected void shutdown(){if(mgr!=null)mgr.save();System.out.println("[DeathMsg] Stopped.");}
}
