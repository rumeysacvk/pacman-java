// Rumeysa Çevik

import java.util.ArrayList;


public class BFSPathFinder {
    private static final int[] D_ROWS = {-1, 1, 0, 0};
    private static final int[] D_COLS = {0, 0, -1, 1};

    //Returns full shortest path from start to goal.
    //Returns null if no path exists.
    public ArrayList<Position> getFullShortestPath(Position start, Position goal, MapData mapData) {
        if (start == null || goal == null || mapData == null) {
            return null;
        }

        // If start and goal are the same, return a single-element path.
        if (start.equals(goal)) {
            ArrayList<Position> single = new ArrayList<>();
            single.add(start);
            return single;
        }

        int rows = mapData.getRows();
        int cols = mapData.getCols();

        boolean[][] visited = new boolean[rows][cols];
        Position[][] parent = new Position[rows][cols];

        Queue<Position> queue = new Queue<>();
        queue.enqueue(start);
        visited[start.getRow()][start.getCol()] = true;

        while (!queue.isEmpty()) {
            Position current = queue.dequeue();

            if (current.equals(goal)) {
                return buildPath(start, goal, parent);
            }

            int currentRow = current.getRow();
            int currentCol = current.getCol();

            //Explore neighbors
            for (int i = 0; i < 4; i++) {
                int nextRow = currentRow + D_ROWS[i];
                int nextCol = currentCol + D_COLS[i];

                if (mapData.isValidMove(nextRow, nextCol) && !visited[nextRow][nextCol]) {
                    visited[nextRow][nextCol] = true;
                    parent[nextRow][nextCol] = current;
                    queue.enqueue(new Position(nextRow, nextCol));
                }
            }
        }

        //Goal was reached.
        return null;
    }

    // Optional helper: returns only the first move from start toward goal.
    public Position getNextStep(Position start, Position goal, MapData mapData) {
        ArrayList<Position> path = getFullShortestPath(start, goal, mapData);
        if (path == null || path.size() < 2) {
            return null;
        }
        return path.get(1);
    }

    // Reconstructs path from goal back to start using parent links.
    private ArrayList<Position> buildPath(Position start, Position goal, Position[][] parent) {
        ArrayList<Position> reversePath = new ArrayList<>();
        Position current = goal;

        while (current != null) {
            reversePath.add(current);
            if (current.equals(start)) {
                break;
            }
            current = parent[current.getRow()][current.getCol()];
        }

        // Safety check: if we never reached start, path is invalid.
        if (!reversePath.get(reversePath.size() - 1).equals(start)) {
            return null;
        }

        ArrayList<Position> path = new ArrayList<>();
        for (int i = reversePath.size() - 1; i >= 0; i--) {
            path.add(reversePath.get(i));
        }

        return path;
    }
    
}
