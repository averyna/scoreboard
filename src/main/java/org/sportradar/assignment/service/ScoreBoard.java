package org.sportradar.assignment.service;

import java.util.TreeSet;
import org.sportradar.assignment.domain.Game;


public interface ScoreBoard {

    String startGame(String homeTeam, String awayTeam);

    boolean updateScore(String gameId, int homeScore, int awayScore);

    boolean finishGame(String gameId);

    TreeSet<Game> getSummary();
}
