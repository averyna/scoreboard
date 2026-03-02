package org.sportradar.assignment.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import org.sportradar.assignment.domain.Game;


/**
 * InMemoryScoreBoard is an in-memory implementation of the ScoreBoard interface that allows
 * managing and maintaining a scoreboard for sports games. It uses a thread-safe map to store the
 * games and supports operations like starting a new game, updating game scores, finishing games,
 * and retrieving a summary of all games.
 */
public class InMemoryScoreBoard implements ScoreBoard {


    /**
     * A thread-safe map that holds the mapping of game IDs to {@link Game} instances. This map acts
     * as the main storage for the in-memory scoreboard, where the key is a unique game ID, and the
     * value is a {@link Game} object containing details about the game, such as the participating
     * teams, scores, and start time.
     */
    private final Map<String, Game> games = new ConcurrentHashMap<>();

    /**
     * A Comparator that defines the sorting order for {@link Game} objects used in the scoreboard.
     * Games are sorted primarily by the total score (sum of home and away scores) in descending
     * order. In the case of ties in total score, games are further sorted by their start time in
     * descending order.
     */
    public static final Comparator<Game> COMPARATOR = Comparator
            .comparingInt((Game g) -> g.getHomeScore() + g.getAwayScore())
            .thenComparing(Game::getStartTime)
            .reversed();

    /**
     * A read-write lock used to control concurrent access to shared resources in the
     * {@code InMemoryScoreBoard}. The {@code lock} is critical for maintaining thread safety during
     * operations such as starting, updating, finishing games, and retrieving the scoreboard
     * summary.
     */
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    @Override
    public String startGame(String homeTeam, String awayTeam) {
        lock.writeLock().lock();
        try {
            validateInput(homeTeam, awayTeam);

            final Game game = new Game(homeTeam, awayTeam);
            final String gameId = game.getId();
            games.put(gameId, game);
            return gameId;
        } finally {
            lock.writeLock().unlock();
        }

    }

    @Override
    public boolean updateScore(String gameId, int homeScore, int awayScore) {
        lock.writeLock().lock();
        try {
            if (homeScore < 0 || awayScore < 0) {
                throw new IllegalArgumentException("Please provide positive integers for scores");
            }
            final Game game = games.get(gameId);
            if (game == null) {
                throw new IllegalArgumentException("Provided game id is incorrect: " + gameId);
            }
            game.setHomeScore(homeScore);
            game.setAwayScore(awayScore);
            return true;
        } finally {
            lock.writeLock().unlock();
        }

    }

    @Override
    public boolean finishGame(String gameId) {
        lock.writeLock().lock();
        try {
            final Game removed = games.remove(gameId);
            if (removed == null) {
                throw new IllegalArgumentException("Provided game id is incorrect: " + gameId);
            }
            return true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Retrieves a summary of all games, sorted by the total score in descending order. In case of
     * ties, games are further sorted by their start time in descending order.
     *
     * @return a TreeSet containing games sorted first by total score (highest to lowest), and then
     * by start time (most recent to oldest) in case of ties.
     */
    @Override
    public TreeSet<Game> getSummary() {
        lock.readLock().lock();
        try {
            final TreeSet<Game> result = new TreeSet<>(COMPARATOR);
            result.addAll(new ArrayList<>(games.values()));

            return result;
        } finally {
            lock.readLock().unlock();
        }
    }


    private static void validateInput(String homeTeam, String awayTeam) {
        if (homeTeam == null || awayTeam == null
                || homeTeam.isBlank() || awayTeam.isBlank()
                || homeTeam.equalsIgnoreCase(awayTeam)) {
            throw new IllegalArgumentException("Please provide names of the teams");
        }
    }
}
