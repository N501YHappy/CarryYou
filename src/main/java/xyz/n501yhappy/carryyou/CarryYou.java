package xyz.n501yhappy.carryyou;

import carryyou.api.CarryyouAPI;
import neko.nms.NMSLoader;
import java.util.logging.Level;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.n501yhappy.carryyou.commands.MainCommand;
import xyz.n501yhappy.carryyou.configs.ConfigLoader;
import xyz.n501yhappy.carryyou.depends.dominion.DominionService;
import xyz.n501yhappy.carryyou.depends.gsit.GSitService;
import xyz.n501yhappy.carryyou.depends.residence.ResidenceService;
import xyz.n501yhappy.carryyou.depends.worldguard.WorldguardService;
import xyz.n501yhappy.carryyou.listeners.*;
import xyz.n501yhappy.carryyou.runnables.BreakRunnable;
import xyz.n501yhappy.carryyou.runnables.StateEffector;
import xyz.n501yhappy.carryyou.services.BreakService;
import xyz.n501yhappy.carryyou.services.CarryBlockService;
import xyz.n501yhappy.carryyou.services.CooldownService;
import xyz.n501yhappy.carryyou.services.MessageService;
import xyz.n501yhappy.carryyou.services.CarryService;
import xyz.n501yhappy.carryyou.services.NotificationService;
import xyz.n501yhappy.carryyou.services.carryservice.CarryActionService;
import xyz.n501yhappy.carryyou.utils.CarryLogger;
import xyz.n501yhappy.carryyou.utils.methods.RideMethod;
import adapts.impl.Version;

public final class CarryYou extends JavaPlugin {
    public static JavaPlugin instance;

    private MessageService messageService;
    private NotificationService notificationService;
    private CarryBlockService carryBlockService;
    private CooldownService cooldownService;
    private CarryService carryService;
    private BreakService breakService;

    private Metrics metrics;
    private boolean versionReady;

    public static final NamespacedKey CARRIED_BLOCK_KEY = new NamespacedKey("carryyou","carried_block");

    @Override
    public void onLoad() {
        instance = this;

        messageService = new MessageService();
        notificationService = new NotificationService();
        new CarryLogger(this, notificationService,getLogger());

        try {
            Version.init(getLogger());
            versionReady = true;
        } catch (Exception e) {
            CarryLogger.error(messageService.getMessage("Plugin.plugin-error"), e);
            return;
        }

        WorldguardService.getInstance().registerFlag();

        carryBlockService = new CarryBlockService();
        cooldownService = new CooldownService();
        carryService = new CarryService(
                carryBlockService,
                cooldownService,
                new RideMethod(),
                messageService,
                notificationService);

        CarryyouAPI.registerCarryManager(carryService);
    }

    @Override
    public void onEnable() {
        if (!versionReady) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        ConfigLoader.load(this, messageService);


        ResidenceService.getInstance().registerFlag();
        DominionService.getInstance().registerFlag();
        GSitService.getInstance().registerListener(this);

        NMSLoader.init((level, message, error) -> {
            if (error != null) CarryLogger.error(message, error);
            else if (level == Level.WARNING) CarryLogger.warn(message);
            else CarryLogger.info(message);
        });

        breakService = new BreakService(messageService);

        CarryActionService carryActionService = new CarryActionService(carryService, carryBlockService, cooldownService);
        getServer().getPluginManager().registerEvents(new CarryListener(carryService, carryActionService), this);
        getServer().getPluginManager().registerEvents(new BreakListener(carryService, notificationService, messageService, breakService), this);
        getServer().getPluginManager().registerEvents(new CarryCleanupListener(carryService, breakService), this);
        getServer().getPluginManager().registerEvents(new CarryProtection(carryService), this);
        getServer().getPluginManager().registerEvents(new CreeperCharge(carryService), this);
        getServer().getPluginManager().registerEvents(new CycleListener(carryService), this);
        getServer().getPluginManager().registerEvents(new PluginListener(), this);
        getServer().getPluginManager().registerEvents(new PickCarriedBlock(carryService, carryBlockService), this);

        getCommand("carryyou").setExecutor(new MainCommand(carryService, notificationService, messageService, this));

        Version.getAdapts().GlobalRegionScheduler_runAtFixedRate(this,
                new BreakRunnable(this, breakService, carryService, notificationService, messageService), 20L, 1);
        Version.getAdapts().GlobalRegionScheduler_runAtFixedRate(this,
                new StateEffector(this, 20), 20L, 20);

        if(ConfigLoader.check_update) Version.getAdapts().AsyncScheduler_run(this, () -> new VersionCheck(this, messageService).checkVersion());

        CarryLogger.info(messageService.getMessage("Plugin.plugin-enabled"));

        metrics = new Metrics(this, 29710);
    }

    @Override
    public void onDisable() {
        if (carryService != null) carryService.cleanup();
        if (carryBlockService != null) carryBlockService.cleanup();
        if (Version.getAdapts() != null) Version.getAdapts().cancelTasks(this);
        if (metrics != null) metrics.shutdown();
        CarryLogger.info(messageService.getMessage("Plugin.plugin-disabled"));
    }

    public static CarryYou getInstance() {
        return (CarryYou) instance;
    }
}
