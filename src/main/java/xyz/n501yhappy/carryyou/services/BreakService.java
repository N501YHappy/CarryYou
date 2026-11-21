package xyz.n501yhappy.carryyou.services;

import xyz.n501yhappy.carryyou.configs.ConfigLoader;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks break-free progress for carried players.
 *
 * <p>{@link xyz.n501yhappy.carryyou.runnables.BreakRunnable} drives the per-tick
 * loop, while this service owns the score state and builds the progress bar.
 * Listeners add score or clear a player's progress through this service.
 */
public class BreakService {
    private static final int TARGET_SCORE = 20;
    private static final long TIMEOUT_TIME = 2 * 1000L;

    private final Map<UUID, Integer> score = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastActionTime = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSubTime = new ConcurrentHashMap<>();

    private final MessageService messageService;

    /**
     * Creates the service.
     *
     * @param messageService service used for the fallback progress-bar text
     */
    public BreakService(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * Adds score for a player and records the action time.
     *
     * @param uuid   player UUID
     * @param amount score to add
     */
    public void addScore(UUID uuid, int amount) {
        score.merge(uuid, amount, Integer::sum);
        lastActionTime.put(uuid, System.currentTimeMillis());
    }

    /**
     * Clears all tracked state for a player.
     *
     * @param uuid player UUID
     */
    public void removePlayer(UUID uuid) {
        score.remove(uuid);
        lastActionTime.remove(uuid);
        lastSubTime.remove(uuid);
    }

    /**
     * Returns a snapshot of the players with tracked progress.
     *
     * @return a copy of the tracked UUID set
     */
    public Set<UUID> trackedPlayers() {
        return new HashSet<>(score.keySet());
    }

    /**
     * Checks whether the player has not clicked for longer than the timeout.
     *
     * @param uuid player UUID
     * @param now  current time in milliseconds
     * @return {@code true} if the progress should be reset due to inactivity
     */
    public boolean isTimedOut(UUID uuid, long now) {
        Long last = lastActionTime.get(uuid);
        return last != null && now - last > TIMEOUT_TIME;
    }

    /**
     * Decays the player's score according to the configured clicks per second.
     *
     * @param uuid player UUID
     * @param now  current time in milliseconds
     */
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

    /**
     * Checks whether the player has enough score to break free.
     *
     * @param uuid player UUID
     * @return {@code true} if the target score has been reached
     */
    public boolean hasReachedTarget(UUID uuid) {
        return score.getOrDefault(uuid, 0) >= TARGET_SCORE;
    }

    /**
     * Builds the progress bar for a player.
     *
     * @param uuid player UUID
     * @return the formatted progress bar
     */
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

    /**
     * Returns the tracked player's score, primarily for diagnostics.
     *
     * @param uuid player UUID
     * @return current score, or {@code 0} if not tracked
     */
    public int getScore(UUID uuid) {
        return score.getOrDefault(uuid, 0);
    }
}
