This project is implemented as a simple in-memory library.
It is framework-agnostic and can be integrated into any type of application
(e.g., REST API, CLI, message-driven system).


com.scoreboard
├── domain
│     ├── Game.java
│     └── GameId.java
├── service
│     ├── ScoreBoard.java
│     └── InMemoryScoreBoard.java
└── exception
├── GameAlreadyExistsException.java
└── GameNotFoundException.java


Game:
    id
    hometeam
    awayTeam
    homeScore
    awayScore
    startTime

Map<String, Game>

ScoreBoard:
    startGame(homeTeam, awayTeam) -> return gameId
    updateScore(gameId, homeScore, awayScore) -> true/false
    finishGame(gameId) - true/false
    getSummaryOrderedByTotalScore(totalScore) - List<Game> (ordered?)