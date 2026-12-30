// Rumeysa Çevik

public class Blinky extends Enemy {

    public Blinky(Position pos) {
        super(pos);
    }

    public Blinky(Position pos, BFSPathFinder finder) {
        super(pos, finder);
    }

    @Override
    public Position selectTarget(Player player, MapData mapData) {
        Position[] corners = mapData.getCorners();
        Position playerPos = player.getPos();

        Position bestCorner = null;
        int bestDist = Integer.MAX_VALUE;

        for (Position corner : corners) {
            int dist = manhattanDistance(playerPos, corner);

            //keeps first corner on ties
            if (dist < bestDist) {
                bestDist = dist;
                bestCorner = corner;
            }
        }

        return bestCorner;
    }

    private int manhattanDistance(Position a, Position b) {
        return Math.abs(a.getRow() - b.getRow()) + Math.abs(a.getCol() - b.getCol());
    }
}
