# DSA-2 Student Case Study Execution Report

## Overview

This project contains three standalone Java programs, each implementing a real-world case study using advanced data structures and algorithms as part of the DSA-2 curriculum.

| # | File | Topic | CO |
|---|------|--------|----|
| 1 | `CaseStudy1_SpotifyAVL.java` | Spotify Backend — Recently Played Index using AVL Tree | CO1 |
| 2 | `CaseStudy2_AmazonPersistentSegTree.java` | Amazon Warehouse — Point-in-Time Inventory Snapshots using Persistent Segment Tree | CO2 |
| 3 | `CaseStudy3_TwitterBoundedBFS.java` | X (Twitter) — Retweet-Reach Prediction using Bounded BFS on Follower Graph | CO3 |

---

## Prerequisites

- **Java JDK 11 or above** (tested on JDK 17/21)
- No external libraries required — pure Java standard library only

To check your Java version:
```bash
java -version
javac -version
```

---

## How to Compile & Run

Each file is a self-contained single-class program. Compile and run them individually:

### Case Study 1 — Spotify AVL Tree
```bash
javac CaseStudy1_SpotifyAVL.java
java CaseStudy1_SpotifyAVL
```

### Case Study 2 — Amazon Persistent Segment Tree
```bash
javac CaseStudy2_AmazonPersistentSegTree.java
java CaseStudy2_AmazonPersistentSegTree
```

### Case Study 3 — Twitter Bounded BFS
```bash
javac CaseStudy3_TwitterBoundedBFS.java
java CaseStudy3_TwitterBoundedBFS
```

---

## Case Study Details

---

### Case Study 1 — Spotify AVL Tree (CO1)

**Problem:** Spotify needs to efficiently retrieve a user's *k* most recently played tracks without scanning the full history.

**Solution:** AVL Tree keyed in **descending timestamp order** (larger timestamp → LEFT subtree), so an in-order traversal naturally visits the most recent tracks first. An early-stop mechanism terminates traversal as soon as *k* results are collected.

**Key Convention:**
- Larger timestamp → **LEFT** (more recent)
- Smaller timestamp → **RIGHT** (older)
- Balance Factor `bf = h(LEFT) − h(RIGHT)`
- Rotation triggered when `|bf| > 1`

**What the program demonstrates:**
- Q1(a): Inserts 11 timestamps in arrival order, printing each rotation (LL/RR) as it occurs
- Q1(b): `topKDescending(root, k=5)` — in-order traversal with early-stop; returns `[50400, 46800, 43200, 39600, 36000]`
- Q1(c): Quantitative comparison — AVL Tree vs Sorted ArrayList over 1 year at n=10,000

**Complexity:**
| Operation | AVL Tree | Sorted ArrayList |
|-----------|----------|-----------------|
| Insert | O(log n) | O(n) |
| Top-K Read | O(k + log n) | O(1) |
| Total/year (n=10,000) | ~1.32M ops | ~54.77M ops |

**Result:** AVL Tree is ~41× more efficient per year.

---

### Case Study 2 — Amazon Persistent Segment Tree (CO2)

**Problem:** Amazon warehouse managers need to query inventory totals at any *past point in time* (e.g., "what was the stock of SKUs 3–6 at 11:30 AM?") without storing full copies of the array for every update.

**Solution:** A **Persistent Segment Tree** using *path copying* + *structural sharing*. Each update creates only `O(log n)` new nodes, keeping the old root intact and all previous versions queryable.

**Design Paradigms:**
1. **Divide & Conquer** — O(log n) tree height
2. **Path Copying** — O(log n) new nodes per version (only root-to-leaf path is copied)
3. **Structural Sharing** — unchanged subtrees are shared by pointer across versions

**Versions simulated:**

| Version | Time | Operation | New Nodes | Total Nodes |
|---------|------|-----------|-----------|-------------|
| v0 | Morning | Initial build (n=8) | 15 (= 2n−1) | 15 |
| v1 | 09:15 | stock[3] += 50 | 3 (= log₂8) | 18 |
| v2 | 10:00 | stock[6] −= 4 | 3 | 21 |
| v3 | 11:00 | stock[3] −= 12 | 3 | 24 |

**What the program demonstrates:**
- Q2(a): Build & update recurrences verified via Master Theorem; node counts verified against n=8
- Persistence invariant: querying v0 after v1 is applied still returns the original value ✓
- Q2(b): Memory savings — Persistent Seg Tree vs Naive full snapshots at n=10⁶

**Memory comparison (n=10⁶, 3 updates/day, 1 year):**
| Metric | Naive O(n) | Persistent Seg Tree |
|--------|------------|---------------------|
| Memory/update | 10⁶ integers | 20 nodes |
| Annual total | ~1.095 billion | ~21,900 nodes |
| **Savings** | — | **~50,000×** |

---

### Case Study 3 — X (Twitter) Bounded BFS (CO3)

**Problem:** When a tweet is posted, Twitter needs to predict its 10-minute retweet reach (the set of users who could see and retweet it within 3 hops) — all within a 500 ms p99 SLA.

**Solution:** **Bounded BFS** on the follower graph, limited to `maxDepth = 3`. A `HashSet` visited-set prevents double-counting users reachable via multiple paths (e.g., user E is reachable via both B and C; the visited-set ensures E is counted exactly once).

**Graph used (9-node subgraph A–I):**
```
A → B, C
B → D, E
C → E, F      ← E appears again (overlap)
D → G
E → G, H      ← G appears again (overlap)
F → H, I      ← H appears again (overlap)
```
Edge X→Y means "X is followed by Y" (Y receives X's tweet).

**What the program demonstrates:**
- Q(a): Full step-by-step BFS trace table — dequeued node, depth, neighbours, visited-set after each step
- Overlap resolution table showing why E, G, H are each counted exactly once
- Q(b): Clean `bfsBounded()` Java implementation with 3 TODOs filled in:
  - **TODO 1** — depth pruning (`if depth == maxDepth: skip expansion`)
  - **TODO 2** — visited check (`!visited.contains(v)`)
  - **TODO 3** — accumulate reached set (source excluded by pre-add)
- Q(c): Capacity analysis showing why sharding is required at real Twitter scale

**BFS Result:** Tweet by A reaches **8 users** — {B, C, D, E, F, G, H, I}

**Capacity at scale:**
| Approach | Visits | Est. Time | Feasible at 500 ms? |
|----------|--------|-----------|----------------------|
| Visited-set BFS | ~8.775 billion | ~17,550 s | ❌ Needs sharding |
| Naive BFS (no visited-set) | ≥12.5 billion | ~25,000 s | ❌ Completely infeasible |
| Sharded visited-BFS | ~25M per shard | ~50 ms/shard | ✅ With sharding |

---

## Project Structure

```
.
├── CaseStudy1_SpotifyAVL.java
├── CaseStudy2_AmazonPersistentSegTree.java
├── CaseStudy3_TwitterBoundedBFS.java
└── README.md
```

---

## Course Outcome Mapping

| CO | Description | Case Study |
|----|-------------|------------|
| CO1 | Apply tree data structures (AVL) for efficient search and retrieval | Case Study 1 |
| CO2 | Analyze algorithm design paradigms and complexity (Divide & Conquer, persistence) | Case Study 2 |
| CO3 | Design and analyze graph algorithms (BFS, traversal, complexity) | Case Study 3 |

---

*Koneru Lakshmaiah Education Foundation — Department of FED*
