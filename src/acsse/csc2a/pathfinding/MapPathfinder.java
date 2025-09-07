package acsse.csc2a.pathfinding;


import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import acsse.csc2a.datastructures.ArrayList;
import acsse.csc2a.datastructures.PriorityQueue;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.paint.Color;

public class MapPathfinder {
    public static class PathResult {
        public List<Node> path;
        public Node[][] grid;
    }

    private static final int[] DX = {0, 1, 0, -1};
    private static final int[] DY = {-1, 0, 1, 0};

    //A*
    public PathResult findPath(Image image, Node start, Node end, boolean crimeAware, double crimeThreshold) {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        PixelReader reader = image.getPixelReader();

        Node[][] grid = new Node[width][height];
        boolean[][] isGreyPixel = new boolean[width][height];

        // Initialize grid and isGreyPixel array
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Color color = reader.getColor(x, y);
                isGreyPixel[x][y] = isGrey(color);
                grid[x][y] = new Node(x, y, isGreyPixel[x][y]);
            }
        }

        if (!grid[start.x][start.y].walkable || !grid[end.x][end.y].walkable) {
            System.out.println("Start or End must be on a walkable (grey) road.");
        }

        Node startNode = grid[start.x][start.y];
        Node endNode = grid[end.x][end.y];
        startNode.gCost = 0;
        startNode.hCost = heuristic(startNode, endNode);

        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble(Node::fCost));
        boolean[][] closed = new boolean[width][height];
        open.add(startNode);

        while (!open.isEmpty()) {
            Node current = open.poll();
            if (current == endNode) break; // Early exit when the end node is reached
            closed[current.x][current.y] = true;

            for (int i = 0; i < 4; i++) {
                int nx = current.x + DX[i], ny = current.y + DY[i];
                if (nx < 0 || ny < 0 || nx >= width || ny >= height) continue;

                Node neighbor = grid[nx][ny];
                if (!neighbor.walkable || closed[nx][ny]) continue;

                Color color = reader.getColor(nx, ny);
                double weight = crimeAware ? getCrimeScore(color) : 1.0;
                if (crimeAware && weight > crimeThreshold) continue;

                double tentativeG = current.gCost + weight;
                if (tentativeG < neighbor.gCost) {
                    neighbor.gCost = tentativeG;
                    neighbor.hCost = heuristic(neighbor, endNode);
                    neighbor.parent = current;
                    open.add(neighbor);
                }
            }
        }

        List<Node> path = new ArrayList<>();
        Node p = endNode;
        while (p != null) {
            path.add(p);
            p = p.parent;
        }
        Collections.reverse(path); // Reverse to get path from start to end

        PathResult result = new PathResult();
        result.path = path;
        result.grid = grid;
        return result;
    }

    private double heuristic(Node a, Node b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y); // Manhattan distance
    }

    public static boolean isGrey(Color c) {
        double r = c.getRed() * 255;
        double g = c.getGreen() * 255;
        double b = c.getBlue() * 255;

        // Roads are generally light grey but not pure white
        boolean lightGrey = r > 180 && g > 180 && b > 180 && r < 245 && g < 245 && b < 245;

        // Ensure the RGB values are similar (grey-ish), but not exactly equal (to avoid buildings)
        boolean balancedGrey = Math.abs(r - g) < 15 && Math.abs(g - b) < 15 && Math.abs(r - b) < 15;

        // Avoid red/pink hues (common in labels or hospital areas on maps)
        boolean notRed = !(r > g + 20 && r > b + 20);

        return lightGrey && balancedGrey && notRed;
    }

    public static double getCrimeScore(Color color) {
        if (isGrey(color)) {
            double brightness = color.getBrightness();
            return 1.0 + (1.0 - brightness) * 9.0; // Higher brightness = lower crime score
        }
        return Double.POSITIVE_INFINITY; // Non-grey pixels are treated as non-walkable
    }
}
