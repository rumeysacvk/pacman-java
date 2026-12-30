# Pac-Man in Java

A Pac-Man game with ghosts that chase the player using breadth-first search, and a rewind feature that plays the round backwards after it ends.

Built in Spring 2026 for CMPE 160 (Object-Oriented Programming) at Boğaziçi University.

| Start | Playing | Rewind |
|---|---|---|
| ![Start](screenshots/start_screen.png) | ![Playing](screenshots/playing_state.png) | ![Rewind](screenshots/backtracking_state.png) |

## Features

- **Shortest-path enemies:** every ghost moves with BFS but picks a different target.
  - Pinky follows the player.
  - Blinky goes to the corner closest to the player.
  - Inky follows the player 60% of the time and moves randomly otherwise.
- **Rewind:** each step is saved as a snapshot on a stack, then popped to play the round backwards.
- **Custom data structures:** generic array-based `Queue<T>` and `Stack<T>`.
- **Input buffering:** a requested turn is applied as soon as it becomes possible.
- The map is loaded from a text file in `data/`.

## Controls

| Key | Action |
|---|---|
| Arrow keys | Move |
| Space | Start |
| P | Pause / resume |
| R | Rewind after winning or losing |
| Q | Quit |

## Run

1. Install a JDK.
2. Download `StdDraw.java` from the [Princeton standard libraries](https://introcs.cs.princeton.edu/java/stdlib/) into `src/`.
3. From the project folder:

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

## Credits

The renderer and some starter files (including `MapData` and `Position`) were provided by the course. Graphics use StdDraw from Princeton.
