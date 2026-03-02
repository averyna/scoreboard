package org.sportradar.assignment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sportradar.assignment.domain.Game;

class InMemoryScoreBoardTest {

    private ScoreBoard scoreBoard;

    @BeforeEach
    void setUp() {
        scoreBoard = new InMemoryScoreBoard();
    }


    // start match

    @Test
    void shouldStartGameWithInitialScoreZeroZero() {
        scoreBoard.startGame("Mexico", "Canada");

        TreeSet<Game> games = scoreBoard.getSummary();

        assertEquals(1, games.size());
        Game game = games.first();

        assertEquals("Mexico", game.getHomeTeam());
        assertEquals("Canada", game.getAwayTeam());
        assertEquals(0, game.getHomeScore());
        assertEquals(0, game.getAwayScore());
    }

    @Test
    void shouldThrowWhenHomeTeamIsEmpty() {
        String homeTeam = "";
        assertThrows(IllegalArgumentException.class, () ->
                scoreBoard.startGame(homeTeam, "Canada"));
    }

    @Test
    void shouldThrowWhenAwayTeamIsNull() {
        String awayTeam = null;
        assertThrows(IllegalArgumentException.class, () ->
                scoreBoard.startGame("Canada", awayTeam));
    }

    @Test
    void shouldThrowWhenHomeTeamEqualsAwayTeam() {
        assertThrows(IllegalArgumentException.class, () ->
                scoreBoard.startGame("Canada", "Canada"));
    }

    // update match

    @Test
    void shouldUpdateExistingGame() {
        final String gameId = scoreBoard.startGame("Mexico", "Canada");

        assertTrue(scoreBoard.updateScore(gameId, 0, 1));

        final TreeSet<Game> games = scoreBoard.getSummary();
        assertEquals(0, games.first().getHomeScore());
        assertEquals("Mexico", games.first().getHomeTeam());
        assertEquals(1, games.first().getAwayScore());
        assertEquals("Canada", games.first().getAwayTeam());

    }

    @Test
    void shouldThrowWhenUpdatingNonExistentGame() {
        scoreBoard.startGame("Mexico", "Canada");
        assertThrows(IllegalArgumentException.class, () ->
                scoreBoard.updateScore("random-id", 1, 1));
    }

    @Test
    void shouldThrowWhenUpdatingWithNegativeScore() {
        final String gameId = scoreBoard.startGame("Mexico", "Canada");
        assertThrows(IllegalArgumentException.class, () ->
                scoreBoard.updateScore(gameId, -1, 1));
    }

    // finish match

    @Test
    void shouldFinishExistingGame() {
        final String gameId = scoreBoard.startGame("Mexico", "Canada");

        assertTrue(scoreBoard.finishGame(gameId));

        final TreeSet<Game> games = scoreBoard.getSummary();
        final Optional<Game> optionalResult = games.stream()
                .filter(game -> gameId.equals(game.getId()))
                .findAny();

        assertTrue(optionalResult.isEmpty());
    }

    @Test
    void shouldThrowWhenFinishingNonExistentGame() {
        scoreBoard.startGame("Mexico", "Canada");
        assertThrows(IllegalArgumentException.class, () ->
                scoreBoard.finishGame("random-id"));
    }

    // get summary

    @Test
    void shouldGetCorrectSummary() {
        scoreBoard.startGame("Mexico", "Canada");
        scoreBoard.startGame("Brazil", "Peru");
        scoreBoard.startGame("USA", "France");

        assertEquals(3, scoreBoard.getSummary().size());
    }

    @Test
    void shouldGetCorrectSummaryWhenFinishOneOfGames() {
        final String gameId = scoreBoard.startGame("Mexico", "Canada");
        scoreBoard.startGame("Brazil", "Peru");

        scoreBoard.finishGame(gameId);

        assertEquals(1, scoreBoard.getSummary().size());
        assertEquals("Brazil", scoreBoard.getSummary().first().getHomeTeam());
    }

    @Test
    void shouldGetEmptySummaryWhenFinishSingleGame() {
        final String gameId = scoreBoard.startGame("Mexico", "Canada");
        scoreBoard.finishGame(gameId);

        assertTrue(scoreBoard.getSummary().isEmpty());
    }


    @Test
    void shouldGetCorrectSummaryForMultipleTotalScore() {
        final String id1 = scoreBoard.startGame("Mexico", "Canada");
        final String id2 = scoreBoard.startGame("Brazil", "Peru");
        final String id3 = scoreBoard.startGame("USA", "France");

        scoreBoard.updateScore(id1, 3, 3);
        scoreBoard.updateScore(id2, 2, 4);
        scoreBoard.updateScore(id3, 0, 6);

        final TreeSet<Game> games = scoreBoard.getSummary();

        assertEquals(3, games.size());
        assertEquals("USA", games.first().getHomeTeam());
        assertEquals("Mexico", games.last().getHomeTeam());
    }

    @Test
    void shouldGetCorrectSummaryOrderedByHigherTotalScore() {
        final String id1 = scoreBoard.startGame("Mexico", "Canada");
        final String id2 = scoreBoard.startGame("Brazil", "Peru");
        final String id3 = scoreBoard.startGame("USA", "France");

        scoreBoard.updateScore(id1, 3, 3);
        scoreBoard.updateScore(id2, 2, 2);
        scoreBoard.updateScore(id3, 0, 3);

        final TreeSet<Game> games = scoreBoard.getSummary();

        assertEquals(3, games.size());
        assertEquals("Mexico", games.first().getHomeTeam());
        assertEquals("USA", games.last().getHomeTeam());
    }
}