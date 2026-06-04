import java.util.*;

/**
 * CASE STUDY 3: X (Twitter) — Retweet-Reach Prediction
 *               using Bounded BFS on Follower Graph (CO3)
 * Student: Kodi Hasini | Roll: 2520090209
 *
 * Edge X → Y means "X is followed by Y" (Y receives X's tweet).
 * BFS from author A, depth ≤ maxDepth (= 3), alphabetical expansion order.
 * Visited-set (HashSet) prevents double-counting overlapping audiences.
 */
public class CaseStudy3_TwitterBoundedBFS {

    // ─────────────────────────────────────────────
    //  Core bfsBounded implementation
    // ─────────────────────────────────────────────
    static Set<String> bfsBounded(Map<String, List<String>> adj,
                                   String source, int maxDepth) {

        Set<String> visited = new HashSet<>();
        visited.add(source);                                 // mark source first

        // Queue stores [node, depth] pairs
        Deque<Object[]> queue = new ArrayDeque<>();
        queue.offer(new Object[]{source, 0});

        Set<String> reached = new LinkedHashSet<>();        // preserves discovery order

        while (!queue.isEmpty()) {
            Object[] cur   = queue.poll();
            String   u     = (String) cur[0];
            int      depth = (int)    cur[1];

            // TODO 1: pruning — don't expand boundary nodes
            if (depth == maxDepth) continue;

            List<String> nbrs = adj.getOrDefault(u, Collections.emptyList());
            // Sort to enforce alphabetical (deterministic) expansion
            List<String> sorted = new ArrayList<>(nbrs);
            Collections.sort(sorted);

            for (String v : sorted) {
                // TODO 2: visited check — each node processed exactly once
                if (!visited.contains(v)) {
                    visited.add(v);
                    queue.offer(new Object[]{v, depth + 1});
                    // TODO 3: accumulate reached (source excluded by pre-add)
                    reached.add(v);
                } else {
                    System.out.printf("   → %s already visited (skip) when expanding %s%n", v, u);
                }
            }
        }
        return reached;
    }

    // ─────────────────────────────────────────────
    //  Verbose BFS — prints step-by-step trace table
    // ─────────────────────────────────────────────
    static void bfsBoundedVerbose(Map<String, List<String>> adj,
                                   String source, int maxDepth) {

        Set<String>    visited = new LinkedHashSet<>();
        Deque<Object[]> queue  = new ArrayDeque<>();
        visited.add(source);
        queue.offer(new Object[]{source, 0});

        System.out.println("\n═══ Q(a) BFS TRACE TABLE (maxDepth=" + maxDepth + ") ═══");
        System.out.printf("%-10s %-6s %-28s %-20s %-40s%n",
                "Dequeued","Depth","Neighbours found","Enqueued","Visited-set after");
        System.out.println("-".repeat(108));

        Set<String> reached = new LinkedHashSet<>();

        while (!queue.isEmpty()) {
            Object[] cur   = queue.poll();
            String   u     = (String) cur[0];
            int      depth = (int)    cur[1];

            List<String> sorted = new ArrayList<>(adj.getOrDefault(u, Collections.emptyList()));
            Collections.sort(sorted);

            List<String> enqueued  = new ArrayList<>();
            List<String> foundInfo = new ArrayList<>();

            if (depth == maxDepth) {
                System.out.printf("%-10s %-6d %-28s %-20s %-40s%n",
                        u, depth, "depth==maxDepth → no expansion", "—", visited.toString());
                continue;
            }

            for (String v : sorted) {
                if (!visited.contains(v)) {
                    foundInfo.add(v + "(d=" + (depth+1) + ")");
                    visited.add(v);
                    queue.offer(new Object[]{v, depth + 1});
                    reached.add(v);
                    enqueued.add(v + "(d=" + (depth+1) + ")");
                } else {
                    foundInfo.add(v + "(visited—skip!)");
                }
            }

            System.out.printf("%-10s %-6d %-28s %-20s %-40s%n",
                    u, depth,
                    foundInfo.isEmpty() ? "—" : String.join(", ", foundInfo),
                    enqueued.isEmpty()  ? "—" : String.join(", ", enqueued),
                    visited.toString());
        }

        System.out.println("\n(i) Reached set (excluding " + source + "): " + reached);
        System.out.println("    Total users reached: " + reached.size());
    }

    // ─────────────────────────────────────────────
    //  Double-count prevention explanation
    // ─────────────────────────────────────────────
    static void doubleCountTable() {
        System.out.println("\n═══ Overlapping Users — Visited-Set Prevents Double-Count ═══");
        System.out.printf("%-6s %-20s %-18s %-40s%n",
                "User","In-edges from","Predecessor","Why visited-set prevents double-count");
        System.out.println("-".repeat(88));
        System.out.printf("%-6s %-20s %-18s %-40s%n",
                "E","B and C","B (before C)","When C dequeued, E already in visited → skipped");
        System.out.printf("%-6s %-20s %-18s %-40s%n",
                "G","D and E","D (before E)","When E dequeued, G already in visited → skipped");
        System.out.printf("%-6s %-20s %-18s %-40s%n",
                "H","E and F","E (before F)","When F dequeued, H already in visited → skipped");
    }

    // ─────────────────────────────────────────────
    //  Q(c) Capacity analysis
    // ─────────────────────────────────────────────
    static void capacityAnalysis() {
        System.out.println("\n═══ Q(c) Capacity Analysis (500 ms p99 Budget) ═══");
        System.out.println("Assumptions: depth-1 followers=50,000 | avg d2 per follower=500 | avg d3 per d2=500 | overlap=30%");

        long d1Edges  = 50_000L;
        long d2Edges  = d1Edges * 500;           // 25,000,000
        long d3Edges  = d2Edges * 500;           // 12,500,000,000 — but BFS prunes

        long d1New    = d1Edges;
        long d2New    = (long)(d2Edges * 0.7);   // 30% overlap dedup
        long d3New    = (long)(8_750_000_000L * 0.7);

        long d1Visits = d1Edges;
        long d2Visits = d2Edges;
        long d3Visits = 8_750_000_000L;          // as per case study

        System.out.printf("%n%-8s %-20s %-22s %-22s %-18s%n",
                "Depth","Candidate edges","New after 30% dedup","Cumulative distinct","Work (visited BFS)");
        System.out.println("-".repeat(94));
        System.out.printf("%-8d %-20s %-22s %-22s %-18s%n",
                1, fmt(d1Edges), fmt(d1New), fmt(d1New), fmt(d1Visits)+" visits");
        System.out.printf("%-8d %-20s %-22s %-22s %-18s%n",
                2, fmt(d2Edges), fmt(d2New), "~17,550,000", fmt(d2Visits)+" visits");
        System.out.printf("%-8d %-20s %-22s %-22s %-18s%n",
                3, "8,750,000,000", fmt(d3New), "~6.14 billion", fmt(d3Visits)+" visits");

        System.out.println("\n── Feasibility ──");
        System.out.printf("%-30s %-22s %-14s %-14s%n",
                "Approach","Neighbour visits","Est. time","Feasible@500ms?");
        System.out.printf("%-30s %-22s %-14s %-14s%n",
                "Visited-set BFS","~8.775 billion","~17,550 s","NO — needs sharding");
        System.out.printf("%-30s %-22s %-14s %-14s%n",
                "Naive BFS (no visited-set)","≥12.5 billion","~25,000 s","NO — infeasible");
        System.out.printf("%-30s %-22s %-14s %-14s%n",
                "Sharded visited-BFS","~25M per shard","~50 ms/shard","YES — with sharding");

        System.out.println("\nConclusion: At full Twitter scale the visited-set BFS exceeds 500 ms due to graph size.");
        System.out.println("SLA is met via sharding by follower-cluster + parallel microservice execution.");
        System.out.println("Visited-set remains essential for correctness (no double-counting) and performance.");
    }

    static String fmt(long n) {
        if (n >= 1_000_000_000L) return String.format("%.3fB", n / 1e9);
        if (n >= 1_000_000L)     return String.format("%.1fM", n / 1e6);
        if (n >= 1_000L)         return String.format("%.0fK", n / 1e3);
        return String.valueOf(n);
    }

    // ─────────────────────────────────────────────
    //  Main
    // ─────────────────────────────────────────────
    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║  CASE STUDY 3: X (Twitter) Bounded BFS — CO3        ║");
        System.out.println("║  Student: Kodi Hasini | Roll: 2520090209             ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");

        // ── Build follower graph ──
        // Edge X→Y means X is followed by Y (Y receives X's tweets)
        Map<String, List<String>> adj = new LinkedHashMap<>();
        adj.put("A", Arrays.asList("B", "C"));
        adj.put("B", Arrays.asList("D", "E"));
        adj.put("C", Arrays.asList("E", "F"));
        adj.put("D", Arrays.asList("G"));
        adj.put("E", Arrays.asList("G", "H"));
        adj.put("F", Arrays.asList("H", "I"));
        // G, H, I have no outgoing edges in this subgraph

        System.out.println("\nFollower Graph edges (X→Y means Y follows X):");
        for (var entry : adj.entrySet())
            System.out.println("  " + entry.getKey() + " → " + entry.getValue());

        // ── Q(a) Verbose BFS trace ──
        bfsBoundedVerbose(adj, "A", 3);

        // ── Double-count table ──
        doubleCountTable();

        // ── Q(b) Clean bfsBounded output ──
        System.out.println("\n═══ Q(b) bfsBounded — Clean Run ═══");
        Set<String> reached = bfsBounded(adj, "A", 3);
        System.out.println("Reached set: " + reached);
        System.out.println("Total users reached (excluding A): " + reached.size());
        System.out.println("Complexity: O(V + E) for the visited subgraph");

        // ── Q(c) Capacity analysis ──
        capacityAnalysis();

        System.out.println("\nProcess finished with exit code 0");
    }
}
