// Rumeysa Çevik

import java.util.ArrayList;
import java.util.Random;


public class Inky extends Enemy {
    private final Random random = new Random();

    public Inky(Position pos) {
        super(pos);
    }

    public Inky(Position pos, BFSPathFinder finder) {
        super(pos, finder);
    }

    @Override
    public Position selectTarget(Player player, MapData mapData) {
        if (random.nextDouble() < 0.60) {
            return player.getPos();
        }

        ArrayList<Position> neighbors = new ArrayList<>();
        int row = pos.getRow();
        int col = pos.getCol();

        addIfValid(neighbors, row - 1, col, mapData); // UP
        addIfValid(neighbors, row + 1, col, mapData); // DOWN
        addIfValid(neighbors, row, col - 1, mapData); // LEFT
        addIfValid(neighbors, row, col + 1, mapData); // RIGHT

        if (neighbors.isEmpty()) {
            return player.getPos();
        }

        return neighbors.get(random.nextInt(neighbors.size()));
    }

    private void addIfValid(ArrayList<Position> neighbors, int row, int col, MapData mapData){
        if (mapData.isValidMove(row,col)) {
            neighbors.add(new Position(row,col));
        }
    }

}
