package main;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.paint.Color;
import java.util.*;

public class MapPathfinder {
    public static class Node {
        public int x, y;
        public boolean walkable;
        public double gCost = Double.MAX_VALUE, hCost = 0;
        public Node parent;

        public Node(int x, int y, boolean walkable) {
            this.x = x;
            this.y = y;
            this.walkable = walkable;
        }

        public double fCost() {
            return gCost + hCost;
        }
    }

    public static class PathResult {
        public List<Node> path;
        public Node[][] grid;
    }

    private static final int[] DX = {0, 1, 0, -1};
    private static final int[] DY = {-1, 0, 1, 0};

    public PathResult findPath(Image image, Node start, Node end, boolean crimeAware, double crimeThreshold) {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        PixelReader reader = image.getPixelReader();

        Node[][] grid = new Node[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Color color = reader.getColor(x, y);
                boolean walkable = isGrey(color);
                grid[x][y] = new Node(x, y, walkable);
            }
        }

        if (!grid[start.x][start.y].walkable || !grid[end.x][end.y].walkable) {
            throw new IllegalArgumentException("Start or End must be on a walkable (grey) road.");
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
            if (current == endNode) break;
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
        Collections.reverse(path);

        PathResult result = new PathResult();
        result.path = path;
        result.grid = grid;
        return result;
    }

    private double heuristic(Node a, Node b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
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
            return 1.0 + (1.0 - brightness) * 9.0;
        }
        return Double.POSITIVE_INFINITY;
    }
}