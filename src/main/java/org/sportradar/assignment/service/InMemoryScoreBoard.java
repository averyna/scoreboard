package org.sportradar.assignment.service;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import org.sportradar.assignment.domain.Game;

public class InMemoryScoreBoard implements ScoreBoard {

    private final Map<String, Game> games = new HashMap<>();

    @Override
    public String startGame(String homeTeam, String awayTeam) {
        return null;
    }

    @Override
    public boolean updateScore(String gameId, int homeScore, int awayScore) {
        return false;
    }

    @Override
    public boolean finishGame(String gameId) {
        return false;
    }

    @Override
    public TreeSet<Game> getSummary() {
        return null;
    }
}
