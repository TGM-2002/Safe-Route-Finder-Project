package acsse.csc2a.pathfinding;

/**
 * Represents a node in a grid, used for pathfinding.
 * Contains information about the node's coordinates, walkability, 
 * costs (gCost, hCost), and crime score.
 */
public class Node {
    /** The x-coordinate of the node. */
    public int x, y;
    
    /** Indicates if the node is walkable (e.g., not blocked or a wall). */
    public boolean walkable;
    
    /** The cost to reach this node from the start node. */
    public double gCost = Double.POSITIVE_INFINITY;
    
    /** The estimated cost from this node to the end node. */
    public double hCost = 0;
    
    /** The crime score for this node, used for crime-aware pathfinding. */
    public double crimeScore = 0.0;
    
    /** The parent node used for path reconstruction. */
    public Node parent;

    /**
     * Constructor to initialize a node with given coordinates and walkability.
     * 
     * @param x The x-coordinate of the node.
     * @param y The y-coordinate of the node.
     * @param walkable Whether the node is walkable.
     */
    public Node(int x, int y, boolean walkable) {
        this(x, y, walkable, 0.0); // Default crime score set to 0.0
    }

    /**
     * Constructor to initialize a node with given coordinates, walkability, and crime score.
     * 
     * @param x The x-coordinate of the node.
     * @param y The y-coordinate of the node.
     * @param walkable Whether the node is walkable.
     * @param crimeScore The crime score for the node.
     */
    public Node(int x, int y, boolean walkable, double crimeScore) {
        this.x = x;
        this.y = y;
        this.walkable = walkable;
        this.crimeScore = crimeScore;
    }

    /**
     * Gets the crime score of this node.
     * 
     * @return The crime score of the node.
     */
    public double getCrimeScore() {
        return crimeScore;
    }

    /**
     * Sets the crime score of this node.
     * 
     * @param crimeScore The crime score to set.
     */
    public void setCrimeScore(double crimeScore) {
        this.crimeScore = crimeScore;
    }

    /**
     * Calculates the fCost, which is the sum of gCost and hCost.
     * 
     * @return The fCost of the node.
     */
    public double fCost() {
        return gCost + hCost;
    }

    /**
     * Provides a string representation of the node for debugging purposes.
     * 
     * @return A string representation of the node.
     */
    @Override
    public String toString() {
        return String.format("Node(%d, %d) - Walkable: %b, gCost: %.2f, hCost: %.2f, CrimeScore: %.2f", 
                             x, y, walkable, gCost, hCost, crimeScore);
    }
}

