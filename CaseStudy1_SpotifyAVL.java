import java.util.*;

/**
 * CASE STUDY 1: Spotify Backend — Recently Played Index using AVL Tree (CO1)
 * Student: Kodi Hasini | Roll: 2520090209
 *
 * Convention: Larger timestamp → LEFT (more recent), Smaller → RIGHT (older)
 * bf = h(LEFT) - h(RIGHT). Rotation triggered when |bf| > 1.
 */
public class CaseStudy1_SpotifyAVL {

    // ─────────────────────────────────────────────
    //  AVL Node
    // ─────────────────────────────────────────────
    static class AVLNode {
        int timestamp;          // key
        String trackId;         // payload (using timestamp string for demo)
        int height;
        AVLNode left, right;

        AVLNode(int ts) {
            this.timestamp = ts;
            this.trackId   = "track_" + ts;
            this.height    = 1;
        }
    }

    // ─────────────────────────────────────────────
    //  Helper utilities
    // ─────────────────────────────────────────────
    static int height(AVLNode n) {
        return (n == null) ? 0 : n.height;
    }

    static int bf(AVLNode n) {                       // balance factor
        return (n == null) ? 0 : height(n.left) - height(n.right);
    }

    static void updateHeight(AVLNode n) {
        if (n != null)
            n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    // ─────────────────────────────────────────────
    //  Rotations
    // ─────────────────────────────────────────────
    /** Left-rotate (RR case) */
    static AVLNode leftRotate(AVLNode z) {
        AVLNode y  = z.right;
        AVLNode T2 = y.left;
        y.left  = z;
        z.right = T2;
        updateHeight(z);
        updateHeight(y);
        System.out.printf("   [RR] Left-rotate  at pivot %d → new root %d%n", z.timestamp, y.timestamp);
        return y;
    }

    /** Right-rotate (LL case) */
    static AVLNode rightRotate(AVLNode z) {
        AVLNode y  = z.left;
        AVLNode T3 = y.right;
        y.right = z;
        z.left  = T3;
        updateHeight(z);
        updateHeight(y);
        System.out.printf("   [LL] Right-rotate at pivot %d → new root %d%n", z.timestamp, y.timestamp);
        return y;
    }

    // ─────────────────────────────────────────────
    //  Insert  (Larger ts → LEFT, smaller → RIGHT)
    // ─────────────────────────────────────────────
    static AVLNode insert(AVLNode node, int ts) {
        // BST insert
        if (node == null) return new AVLNode(ts);

        if (ts > node.timestamp)          // larger → LEFT
            node.left  = insert(node.left,  ts);
        else if (ts < node.timestamp)     // smaller → RIGHT
            node.right = insert(node.right, ts);
        else
            return node;                  // duplicate — ignore

        updateHeight(node);
        int balance = bf(node);

        // LL: left-heavy, new key went LEFT of left child
        if (balance > 1 && ts > node.left.timestamp)
            return rightRotate(node);

        // RR: right-heavy, new key went RIGHT of right child
        if (balance < -1 && ts < node.right.timestamp)
            return leftRotate(node);

        // LR: left-heavy, new key went RIGHT of left child
        if (balance > 1 && ts < node.left.timestamp) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        // RL: right-heavy, new key went LEFT of right child
        if (balance < -1 && ts > node.right.timestamp) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    // ─────────────────────────────────────────────
    //  topKDescending  (in-order L→Node→R with early-stop)
    //  In-order on this tree visits: largest → smallest (most recent first)
    // ─────────────────────────────────────────────
    static List<String> topKDescending(AVLNode root, int k) {
        List<String> result = new ArrayList<>(k);
        inorder(root, k, result);
        return result;
    }

    private static void inorder(AVLNode node, int k, List<String> result) {
        if (node == null || result.size() == k) return;
        inorder(node.left, k, result);          // LEFT first (larger = recent)
        if (result.size() == k) return;         // prune after left
        result.add(node.trackId);               // visit node
        inorder(node.right, k, result);         // RIGHT last (older)
    }

    // ─────────────────────────────────────────────
    //  Print tree (sideways)
    // ─────────────────────────────────────────────
    static void printTree(AVLNode node, String prefix, boolean isLeft) {
        if (node == null) return;
        System.out.println(prefix + (isLeft ? "├── " : "└── ")
                + node.timestamp + "(bf=" + bf(node) + ")");
        printTree(node.left,  prefix + (isLeft ? "│   " : "    "), true);
        printTree(node.right, prefix + (isLeft ? "│   " : "    "), false);
    }

    // ─────────────────────────────────────────────
    //  In-order traversal list (for verification)
    // ─────────────────────────────────────────────
    static void inorderList(AVLNode node, List<Integer> list) {
        if (node == null) return;
        inorderList(node.left,  list);
        list.add(node.timestamp);
        inorderList(node.right, list);
    }

    // ─────────────────────────────────────────────
    //  Q1(c): Quantitative comparison
    // ─────────────────────────────────────────────
    static void quantitativeAnalysis() {
        int n              = 10_000;
        int insertsPerYear = 10_950;   // ~30/day
        int readsPerYear   = 18_250;   // ~50/day
        int k              = 5;

        double logN = Math.log(n) / Math.log(2);

        double avlInsertCost  = logN;
        double avlReadCost    = k + logN;
        double avlTotal       = insertsPerYear * avlInsertCost + readsPerYear * avlReadCost;

        double listInsertCost = n;          // O(n) shift
        double listReadCost   = 1;          // O(1) read first k
        double listTotal      = insertsPerYear * listInsertCost + readsPerYear * listReadCost;

        System.out.printf("%n═══ Q1(c) Quantitative Analysis (n=%,d) ═══%n", n);
        System.out.printf("%-22s %-18s %-18s%n", "Metric", "AVL Tree", "Sorted ArrayList");
        System.out.printf("%-22s %-18.1f %-18.0f%n", "Insert cost", avlInsertCost, listInsertCost);
        System.out.printf("%-22s %-18.1f %-18.0f%n", "Read cost",   avlReadCost,   listReadCost);
        System.out.printf("%-22s %-18.0f %-18.0f%n","Total ops/yr",avlTotal,      listTotal);
        System.out.printf("Ratio (ArrayList/AVL): %.1f× — AVL requires ~%.0f× less total work/year%n",
                listTotal / avlTotal, listTotal / avlTotal);
    }

    // ─────────────────────────────────────────────
    //  Main
    // ─────────────────────────────────────────────
    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║  CASE STUDY 1: Spotify AVL Tree — CO1               ║");
        System.out.println("║  Student: Kodi Hasini | Roll: 2520090209             ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");

        // ── Q1(a): 11 Insertions in arrival order ──
        int[] arrivals = {32400, 28800, 36000, 25200, 39600, 21600,
                          43200, 18000, 46800, 14400, 50400};

        System.out.println("\n═══ Q1(a) AVL INSERTION (Arrival Order) ═══");
        System.out.println("Insertion order: " + Arrays.toString(arrivals));
        System.out.println("Rotations that occurred:");

        AVLNode root = null;
        for (int ts : arrivals)
            root = insert(root, ts);

        System.out.println("\nFINAL AVL TREE (descending by timestamp = left-heavy):");
        printTree(root, "", false);

        List<Integer> inOrderList = new ArrayList<>();
        inorderList(root, inOrderList);
        System.out.println("\nIn-order traversal (most recent → oldest):");
        System.out.println(inOrderList);

        // ── Q1(b): topKDescending hand trace ──
        System.out.println("\n═══ Q1(b) TOP-K DESCENDING (k = 5) ═══");
        List<String> top5 = topKDescending(root, 5);
        System.out.println("Top 5 timestamps (most recent first):");
        System.out.println(top5);
        System.out.println("Time Complexity (worst case): O(min(n, k) + log n)");

        // ── Q1(c): Quantitative comparison ──
        quantitativeAnalysis();

        System.out.println("\nProcess finished with exit code 0");
    }
}
