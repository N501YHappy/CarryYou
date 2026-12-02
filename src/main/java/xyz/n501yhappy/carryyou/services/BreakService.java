package xyz.n501yhappy.carryyou.services;

import xyz.n501yhappy.carryyou.configs.ConfigLoader;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BreakService {
    private static final int TARGET_SCORE = 20;
    private static final long TIMEOUT_TIME = 2 * 1000L;

    private final Map<UUID, Integer> score = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastActionTime = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSubTime = new ConcurrentHashMap<>();

    private final MessageService messageService;

    public BreakService(MessageService messageService) {
        this.messageService = messageService;
    }

    public void addScore(UUID uuid, int amount) {
        score.merge(uuid, amount, Integer::sum);
        lastActionTime.put(uuid, System.currentTimeMillis());
    }

    public void removePlayer(UUID uuid) {
        score.remove(uuid);
        lastActionTime.remove(uuid);
        lastSubTime.remove(uuid);
    }

    public Set<UUID> trackedPlayers() {
        return new HashSet<>(score.keySet());
    }

    public boolean isTimedOut(UUID uuid, long now) {
        Long last = lastActionTime.get(uuid);
        return last != null && now - last > TIMEOUT_TIME;
    }

    public void decayScore(UUID uuid, long now) {
        Long lastSub = lastSubTime.get(uuid);
        if (lastSub == null || now - lastSub > 1000 / ConfigLoader.needed_cps) {
            lastSubTime.put(uuid, now);
            Integer currentScore = score.get(uuid);
            if (currentScore != null) {
                score.put(uuid, currentScore > 0 ? currentScore - 1 : 0);
            }
        }
    }

    public boolean hasReachedTarget(UUID uuid) {
        return score.getOrDefault(uuid, 0) >= TARGET_SCORE;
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
