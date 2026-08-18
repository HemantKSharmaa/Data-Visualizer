# DSA Visualization Tool

A JavaFX desktop application that visualizes core data structures and
algorithms with step-by-step animations: **Arrays** (sorting & searching),
**Singly Linked Lists**, **Binary Search Trees**, and **Graphs** (BFS/DFS).

This matches the "DSA Visualization Tool" project on your resume — it's a
real, runnable, from-scratch implementation you can push to GitHub.

## Features

- **Sorting (Array tab):** Bubble, Selection, Insertion, and Merge Sort,
  animated bar-by-bar with color-coded compares/swaps/writes.
- **Searching (Array tab):** Linear Search and Binary Search on a
  user-provided or randomly generated sorted array.
- **Linked List tab:** Insert at head, insert at tail, delete by value, and
  traversal — rendered as connected boxes with arrows.
- **Binary Search Tree tab:** Insert, delete (with inorder-successor
  replacement), search, and inorder traversal — rendered as a laid-out tree
  with edges.
- **Graph tab:** BFS and DFS from a chosen start vertex on a user-defined or
  randomly generated undirected graph, rendered in a circular layout.
- **Playback controls everywhere:** Play, Pause, Step forward/back, Reset,
  and an adjustable speed slider.
- **Live complexity + narration panel:** every step shows a plain-English
  description plus a running Big-O / comparisons / swaps / space readout.

## Project structure

```
dsa-visualizer/
├── pom.xml
└── src/main/
    ├── java/com/dsavisualizer/
    │   ├── Main.java              # launcher (works around a JavaFX classpath quirk)
    │   ├── MainApp.java           # top-level UI: 5 tabs wiring views <-> algorithms
    │   ├── algorithm/
    │   │   ├── sorting/           # BubbleSort, SelectionSort, InsertionSort, MergeSort
    │   │   └── search/            # LinearSearch, BinarySearch
    │   ├── model/                 # LinkedListModel, BinarySearchTreeModel, GraphModel
    │   ├── view/                  # ArrayView, LinkedListView, BSTView, GraphView, PlaybackBar
    │   └── util/                  # AnimationStep, StepRecorder, PlaybackController
    └── resources/
        └── style.css
```

**Design notes for your own understanding (and for interviews):**
- Every algorithm/model method returns a `List<AnimationStep>` computed
  ahead of time (via `StepRecorder`), rather than animating live. This keeps
  play/pause/step/scrub trivial and keeps the algorithm code itself
  completely decoupled from JavaFX.
- `PlaybackController` is a single generic engine that drives *any* list of
  steps at an adjustable speed — reused identically by all four tabs.
- Each `*View` class only knows how to render a snapshot and highlight
  indices/node-ids; it has zero algorithm knowledge, so adding a fifth
  structure later just means writing a new model + view pair.

## How to run

### Option A — IntelliJ IDEA / Eclipse (recommended for you, since it's on
your resume's tools list)
1. Open the folder as a Maven project.
2. Let it download the `org.openjfx:javafx-controls` / `javafx-graphics`
   dependencies (declared in `pom.xml`).
3. Run `com.dsavisualizer.Main`.

### Option B — Command line with Maven
```bash
mvn clean javafx:run
```

### Option C — No Maven available
If you don't have Maven, install the JavaFX SDK matching your OS from
https://openjfx.io, then compile/run manually, e.g. on Linux:
```bash
javac --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls -d out $(find src/main/java -name "*.java")
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls -cp out com.dsavisualizer.Main
```

## Verified

This project was compiled against real JavaFX 11 libraries and launched
headlessly during development — it builds clean and renders correctly
(no runtime exceptions on startup). If your local JavaFX version differs
from the `javafx.version` in `pom.xml` (21.0.2), just bump that property to
whatever you have installed.

## Ideas if you want to extend it further (good for the "Present" tense in
your resume bullet)
- Add a fourth sort (Quick Sort) and a graph algorithm (Dijkstra's).
- Add a "compare two algorithms side by side" mode.
- Export the current animation as a GIF for your GitHub README.
