Football World Cup Score Board (Java 17)

A simple in-memory library that manages live football matches and provides a summary ordered by total score.
It is framework-agnostic and can be integrated into any type of application (e.g., REST API, CLI, message-driven system).

## Features
- Start a game (initial score 0–0) with home and away teams.
- Update a game’s score.
- Finish (remove) a game.
- Get a summary ordered by total score (descending), then by most recently started.

## Tech Stack
- Java 17
- JUnit 5 for testing
- Maven 

## Project Structure
src/main/java/org/sportradar/assignment/
    domain/Game.java 
    service/ScoreBoard.java 
    service/InMemoryScoreBoard.java 
src/test/java/org/sportradar/assignment/ 
    service/InMemoryScoreBoardTest.java 