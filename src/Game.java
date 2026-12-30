// Rumeysa Çevik

public class Game {

    public enum GameState {
        START_SCREEN,
        READY,
        PLAYING,
        PAUSED,
        WON,
        LOST,
        BACKTRACKING
    }

    public enum Direction {
        UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1), NONE(0, 0);

        private final int dRow;
        private final int dCol;

        Direction(int dRow, int dCol) {
            this.dRow = dRow;
            this.dCol = dCol;
        }

        public int getDRow() {
            return dRow;
        }

        public int getDCol() {
            return dCol;
        }
    }

    private static final int PLAYER_MOVE_INTERVAL = 10;
    private static final int ENEMY_MOVE_INTERVAL = 15;

    private static final double PLAYER_VISUAL_SPEED = 0.10;
    private static final double ENEMY_VISUAL_SPEED = 0.067;

    private static final double COLLISION_THRESHOLD = 0.50;

    private final Player player;
    private final Enemy[] enemies;
    private GameState gameState;
    private final MapData mapData;

    private long readyStartMillis;
    private int tickCounter;
    private int remainingPellets;
    private boolean quitRequested;

    // Bonus: history stack for rewind snapshots.
    private final Stack<Snapshot> history;

    public Game(Player player, Enemy[] enemies, MapData mapData) {
        this.player = player;
        this.enemies = enemies;
        this.mapData = mapData;
        this.gameState = GameState.START_SCREEN;
        this.readyStartMillis = 0L;
        this.tickCounter = 0;
        this.remainingPellets = countPellets();
        this.quitRequested = false;
        this.history = new Stack<>();
    }

    public Player getPlayer() {
        return player;
    }

    public Enemy[] getEnemies() {
        return enemies;
    }

    public GameState getGameState() {
        return gameState;
    }

    public boolean isQuitRequested() {
        return quitRequested;
    }

    public void requestDirection(Direction direction) {
        if (direction != null) {
            player.setRequestedDirection(direction);
        }
    }

    public void onSpacePressed() {
        if (gameState == GameState.START_SCREEN) {
            gameState = GameState.READY;
            readyStartMillis = System.currentTimeMillis();
        }
    }

    public void onPausePressed() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
        } else if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
        }
    }

    public void onRestartPressed() {
        if (gameState == GameState.LOST || gameState == GameState.WON) {
            gameState = GameState.BACKTRACKING;
        }
    }

    public void onQuitPressed() {
        quitRequested = true;
    }

    public void update() {
        if (gameState == GameState.READY) {
            if (System.currentTimeMillis() - readyStartMillis >= 1000) {
                gameState = GameState.PLAYING;
            }
            return;
        }

        if (gameState == GameState.BACKTRACKING) {
            stepBacktracking();
            return;
        }

        if (gameState != GameState.PLAYING) {
            return;
        }

        tickCounter++;

        // Save pre-step state. We only push this snapshot if at least one logical change happens.
        Snapshot preStep = captureSnapshot(false, -1, -1);

        boolean anyLogicalChange = false;

        MoveOutcome playerOutcome = new MoveOutcome(false, false, -1, -1);
        if (tickCounter % PLAYER_MOVE_INTERVAL == 0) {
            playerOutcome = movePlayerOneTile();
            anyLogicalChange = anyLogicalChange || playerOutcome.playerMoved || playerOutcome.pelletEaten;
        }

        if (tickCounter % ENEMY_MOVE_INTERVAL == 0) {
            boolean enemiesMoved = moveEnemiesOneTile();
            anyLogicalChange = anyLogicalChange || enemiesMoved;
        }

        if (anyLogicalChange) {
            preStep.pelletEaten = playerOutcome.pelletEaten;
            preStep.pelletRow = playerOutcome.pelletRow;
            preStep.pelletCol = playerOutcome.pelletCol;
            history.push(preStep);
        }

        updateVisualPositions();
        checkCollision();
        checkWin();
    }

    private MoveOutcome movePlayerOneTile() {
        Position current = player.getPos();

        Direction requested = player.getRequestedDirection();
        Direction currentDir = player.getCurrentDirection();

        if (requested != Direction.NONE && canMove(current, requested)) {
            currentDir = requested;
            player.setCurrentDirection(currentDir);
        }

        if (currentDir != Direction.NONE && canMove(current, currentDir)) {
            Position next = nextPosition(current, currentDir);
            player.setPos(next);
            player.setMoving(true);
        } else {
            player.setMoving(false);
            return new MoveOutcome(false, false, -1, -1);
        }

        boolean pelletEaten = false;
        int pelletRow = -1;
        int pelletCol = -1;

        Position newPos = player.getPos();
        if (mapData.hasPellet(newPos.getRow(), newPos.getCol())) {
            pelletEaten = true;
            pelletRow = newPos.getRow();
            pelletCol = newPos.getCol();

            mapData.removePellet(newPos.getRow(), newPos.getCol());
            player.addScore(10);
            remainingPellets--;
        }

        return new MoveOutcome(true, pelletEaten, pelletRow, pelletCol);
    }

    private boolean moveEnemiesOneTile() {
        boolean moved = false;

        for (Enemy enemy : enemies) {
            Position before = enemy.getPos();
            enemy.move(player, mapData);
            if (!enemy.getPos().equals(before)) {
                moved = true;
            }
        }

        return moved;
    }

    private void updateVisualPositions() {
        player.setVisualRow(approach(player.getVisualRow(), player.getPos().getRow(), PLAYER_VISUAL_SPEED));
        player.setVisualCol(approach(player.getVisualCol(), player.getPos().getCol(), PLAYER_VISUAL_SPEED));

        for (Enemy enemy : enemies) {
            enemy.setVisualRow(approach(enemy.getVisualRow(), enemy.getPos().getRow(), ENEMY_VISUAL_SPEED));
            enemy.setVisualCol(approach(enemy.getVisualCol(), enemy.getPos().getCol(), ENEMY_VISUAL_SPEED));
        }
    }

    private void checkCollision() {
        for (Enemy enemy : enemies) {
            double dr = player.getVisualRow() - enemy.getVisualRow();
            double dc = player.getVisualCol() - enemy.getVisualCol();
            double dist = Math.sqrt(dr * dr + dc * dc);

            if (dist <= COLLISION_THRESHOLD) {
                gameState = GameState.LOST;
                player.setMoving(false);
                return;
            }
        }
    }

    private void checkWin() {
        if (remainingPellets <= 0) {
            gameState = GameState.WON;
            player.setMoving(false);
        }
    }

    // Bonus: pops one snapshot per update tick and restores previous logical state.
    private void stepBacktracking() {
        if (history.isEmpty()) {
            resetRound();
            gameState = GameState.START_SCREEN;
            return;
        }

        Snapshot snapshot = history.pop();
        applySnapshot(snapshot);
    }

    private Snapshot captureSnapshot(boolean pelletEaten, int pelletRow, int pelletCol) {
        Position[] enemyPositions = new Position[enemies.length];
        Direction[] enemyDirections = new Direction[enemies.length];

        for (int i = 0; i < enemies.length; i++) {
            enemyPositions[i] = enemies[i].getPos();
            enemyDirections[i] = enemies[i].getDirection();
        }

        return new Snapshot(
                player.getPos(),
                player.getCurrentDirection(),
                player.getRequestedDirection(),
                player.getScore(),
                player.isMoving(),
                enemyPositions,
                enemyDirections,
                remainingPellets,
                pelletEaten,
                pelletRow,
                pelletCol
        );
    }

    private void applySnapshot(Snapshot snapshot) {
        player.setPos(snapshot.playerPos);
        player.setCurrentDirection(snapshot.playerCurrentDirection);
        player.setRequestedDirection(snapshot.playerRequestedDirection);
        player.setScore(snapshot.playerScore);
        player.setMoving(snapshot.playerMoving);

        // During rewind, disable smoothing by snapping visual coords directly.
        player.setVisualRow(snapshot.playerPos.getRow());
        player.setVisualCol(snapshot.playerPos.getCol());

        for (int i = 0; i < enemies.length && i < snapshot.enemyPositions.length; i++) {
            enemies[i].setPos(snapshot.enemyPositions[i]);
            enemies[i].setDirection(snapshot.enemyDirections[i]);
            enemies[i].setVisualRow(snapshot.enemyPositions[i].getRow());
            enemies[i].setVisualCol(snapshot.enemyPositions[i].getCol());
        }

        if (snapshot.pelletEaten) {
            mapData.restorePellet(snapshot.pelletRow, snapshot.pelletCol);
        }

        remainingPellets = snapshot.remainingPellets;
    }

    private boolean canMove(Position from, Direction dir) {
        int nr = from.getRow() + dir.getDRow();
        int nc = from.getCol() + dir.getDCol();
        return mapData.isValidMove(nr, nc);
    }

    private Position nextPosition(Position from, Direction dir) {
        return new Position(from.getRow() + dir.getDRow(), from.getCol() + dir.getDCol());
    }

    private double approach(double current, double target, double step) {
        double diff = target - current;
        if (Math.abs(diff) <= step) {
            return target;
        }
        return current + Math.signum(diff) * step;
    }

    private int countPellets() {
        int count = 0;
        for (int r = 0; r < mapData.getRows(); r++) {
            for (int c = 0; c < mapData.getCols(); c++) {
                if (mapData.getTile(r, c) == '.') {
                    count++;
                }
            }
        }
        return count;
    }

    private void resetRound() {
        mapData.resetMap();

        player.setPos(mapData.getPlayerStart());
        player.setVisualRow(mapData.getPlayerStart().getRow());
        player.setVisualCol(mapData.getPlayerStart().getCol());
        player.setCurrentDirection(Direction.NONE);
        player.setRequestedDirection(Direction.NONE);
        player.setMoving(false);
        player.setScore(0);

        Position[] starts = new Position[]{
                mapData.getPinkyStart(),
                mapData.getInkyStart(),
                mapData.getBlinkyStart()
        };

        for (int i = 0; i < enemies.length && i < starts.length; i++) {
            enemies[i].setPos(starts[i]);
            enemies[i].setVisualRow(starts[i].getRow());
            enemies[i].setVisualCol(starts[i].getCol());
            enemies[i].setDirection(Direction.NONE);
        }

        history.clear();
        tickCounter = 0;
        remainingPellets = countPellets();
    }

    private static class MoveOutcome {
        private final boolean playerMoved;
        private final boolean pelletEaten;
        private final int pelletRow;
        private final int pelletCol;

        private MoveOutcome(boolean playerMoved, boolean pelletEaten, int pelletRow, int pelletCol) {
            this.playerMoved = playerMoved;
            this.pelletEaten = pelletEaten;
            this.pelletRow = pelletRow;
            this.pelletCol = pelletCol;
        }
    }

    private static class Snapshot {
        private final Position playerPos;
        private final Direction playerCurrentDirection;
        private final Direction playerRequestedDirection;
        private final int playerScore;
        private final boolean playerMoving;

        private final Position[] enemyPositions;
        private final Direction[] enemyDirections;

        private final int remainingPellets;

        private boolean pelletEaten;
        private int pelletRow;
        private int pelletCol;

        private Snapshot(
                Position playerPos,
                Direction playerCurrentDirection,
                Direction playerRequestedDirection,
                int playerScore,
                boolean playerMoving,
                Position[] enemyPositions,
                Direction[] enemyDirections,
                int remainingPellets,
                boolean pelletEaten,
                int pelletRow,
                int pelletCol
        ) {
            this.playerPos = playerPos;
            this.playerCurrentDirection = playerCurrentDirection;
            this.playerRequestedDirection = playerRequestedDirection;
            this.playerScore = playerScore;
            this.playerMoving = playerMoving;
            this.enemyPositions = enemyPositions;
            this.enemyDirections = enemyDirections;
            this.remainingPellets = remainingPellets;
            this.pelletEaten = pelletEaten;
            this.pelletRow = pelletRow;
            this.pelletCol = pelletCol;
        }
    }
}
