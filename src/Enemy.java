// Rumeysa Çevik

public abstract class Enemy {
    protected Position pos;
    protected Game.Direction direction;
    protected BFSPathFinder finder;

    protected double visualRow;
    protected double visualCol;

    public Enemy(Position pos){
        this.pos = pos;
        this.finder = new BFSPathFinder();
        this.direction = Game.Direction.NONE;
        this.visualRow = pos.getRow();
        this.visualCol = pos.getCol();
    }

    public Enemy(Position pos, BFSPathFinder finder) {
        this.pos = pos;
        this.finder = (finder == null) ? new BFSPathFinder() : finder;
        this.direction = Game.Direction.NONE;
        this.visualRow = pos.getRow();
        this.visualCol = pos.getCol();
    }

    public double getVisualRow() {
        return visualRow;
    }

    public double getVisualCol() {
        return visualCol;
    }

    public void setVisualRow(double visualRow) {
        this.visualRow = visualRow;
    }

    public void setVisualCol(double visualCol) {
        this.visualCol = visualCol;
    }

    public Position getPos() {
        return pos;
    }

    public void setPos(Position pos) {
        this.pos = pos;
    }

    public Game.Direction getDirection() {
        return direction;
    }

    public void setDirection(Game.Direction direction) {
        this.direction = direction;
    }


    // Moves one logical tile toward selected target using BFS.
    public void move(Player player, MapData mapData) {
        Position target = selectTarget(player, mapData);
        if (target == null) {
            direction = Game.Direction.NONE;
            return;
        }

        Position nextStep = finder.getNextStep(pos, target, mapData);
        if (nextStep == null) {
            direction = Game.Direction.NONE;
            return;
        }

        direction = getDirectionFromPositions(pos, nextStep);
        pos = nextStep;
    }

    // Maps two adjacent positions to a direction.
    protected Game.Direction getDirectionFromPositions(Position from, Position to) {
        int dRow = to.getRow() - from.getRow();
        int dCol = to.getCol() - from.getCol();

        if (dRow == -1 && dCol == 0) return Game.Direction.UP;
        if (dRow == 1 && dCol == 0) return Game.Direction.DOWN;
        if (dRow == 0 && dCol == -1) return Game.Direction.LEFT;
        if (dRow == 0 && dCol == 1) return Game.Direction.RIGHT;
        return Game.Direction.NONE;
    }

    // Each ghost class must implement its own target strategy.
    public abstract Position selectTarget(Player player, MapData mapData);

}
