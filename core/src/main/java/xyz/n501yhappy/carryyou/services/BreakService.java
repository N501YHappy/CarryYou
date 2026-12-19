package xyz.n501yhappy.carryyou.services;

import org.bukkit.entity.Player;
import xyz.n501yhappy.carryyou.configs.ConfigLoader;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BreakService {
    private static final int TARGET_SCORE = 20;
    /* 使用纳秒可以让误差尽可能小 */
    private static final long ONE_SECOND = 1_000_000_000L; // 纳秒
    private static final long TIMEOUT_TIME = ONE_SECOND * 2; // 纳秒

    private final Map<UUID, Integer> score = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastActionTime = new ConcurrentHashMap<>();
    /* 累加每次点击(click)的时间差，对于一个时间差，通过 1e9/cps 计算间隔，每次通过取间隔进行扣分，余数继续进行累积 */
    private final Map<UUID, Long> diffRecorder = new ConcurrentHashMap<>();

    private final MessageService messageService;
    private final NotificationService notificationService;


    public BreakService(MessageService messageService, NotificationService notificationService) {
        this.messageService = messageService;
        this.notificationService = notificationService;
    }

    public void click(Player player){
        UUID playerUUID = player.getUniqueId();
        long currentTime = System.nanoTime();
        if (!lastActionTime.containsKey(playerUUID)) lastActionTime.put(playerUUID,currentTime);
        long lastAction = lastActionTime.get(playerUUID);
        long diff = currentTime - lastAction;
        if (diff >= TIMEOUT_TIME){
            remove(playerUUID);
        }else {
            diffRecorder.merge(playerUUID,diff,Long::sum);
            long interval = (long) (ONE_SECOND/ConfigLoader.needed_cps);
            int needToSub = (int) (diffRecorder.get(playerUUID) / interval);
            long remains = (diffRecorder.get(playerUUID) % interval);
            diffRecorder.put(playerUUID,remains);
            subtract(playerUUID,needToSub);
        }
        score.merge(playerUUID,1,Integer::sum);
        lastActionTime.put(playerUUID,currentTime);
        notificationService.title(player,progressBar(playerUUID),
                messageService.getMessage("Break.break-free-subtitle"),0,20,10);
    }

    public boolean reachTarget(UUID uuid){
        if (score.getOrDefault(uuid, 0) >= TARGET_SCORE){
            remove(uuid);
            return true;
        }
        return false;
    }

    public void remove(UUID playerUUID){
        score.remove(playerUUID);
        lastActionTime.remove(playerUUID);
        diffRecorder.remove(playerUUID);
    }

    private boolean subtract(UUID uuid,int score_to_sub){
        if (score.containsKey(uuid)){
            score.put(uuid,(Math.max(0, score.get(uuid) - score_to_sub)));
            return true;
        }
        return false;
    }

    public String progressBar(UUID uuid) {
        Integer currentScore = score.get(uuid);
        int length = ConfigLoader.progress_bar_length;
        if (currentScore == null || length <= 0) {
            return messageService.getMessage("Break.progress-bar-broken");
        }

        StringBuilder sb = new StringBuilder();
        sb.append(ConfigLoader.progress_bar_left);

        int needed = (int) (length * ((double) currentScore / TARGET_SCORE));
        needed = Math.min(needed, length);
        for (int i = 0; i < needed; i++) sb.append(ConfigLoader.progress_bar_filled);
        for (int i = needed; i < length; i++) sb.append(ConfigLoader.progress_bar_empty);

        sb.append(ConfigLoader.progress_bar_right);
        return sb.toString();
    }

    public int getScore(UUID uuid) {
        return score.getOrDefault(uuid, 0);
    }
}
