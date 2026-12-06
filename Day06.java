import java.nio.file.*;
import java.util.*;

void main(String[] args) throws Exception {
    // Run with: java Day06.java          (real input)
    //           java Day06.java sample   (sample input)
    String name = args.length > 0 && args[0].equals("sample") ? "day06-sample" : "day06";
    List<String> lines = Files.readAllLines(Path.of("inputs/" + name + ".txt"));

    IO.println("Part 1: " + part1(lines));
    IO.println("Part 2: " + part2(lines));
}

Map<Integer, Set<Integer>> buildGraph(List<String> lines) {
    Map<Integer, Set<Integer>> graph = new HashMap<>();
    for (String line : lines) {
        int dashIndex = line.indexOf("-");
        int startId = Integer.parseInt(line.substring(0, dashIndex));
        List<Integer> connectedIds = Arrays.stream(line.substring(dashIndex + 1).split(","))
                                           .map(Integer::parseInt)
                                           .toList();
        for (Integer id : connectedIds) {
            graph.computeIfAbsent(startId, k -> new HashSet<>()).add(id);
            graph.computeIfAbsent(id, k -> new HashSet<>()).add(startId);    
        }
    }
    return graph;
}

Integer part1(List<String> lines) {
    Map<Integer, Set<Integer>> graph = buildGraph(lines);
    Map<Integer, Integer> connectedAmount = new HashMap<>(); // id to indegrees
    graph.forEach((id, neighbours) -> connectedAmount.put(id, neighbours.size()));

    Queue<Integer> queue = new ArrayDeque<>();
    connectedAmount.forEach((id, amount) -> {
        if (amount == 2) { // topological sort, base case is if number of neighbours == 2 (all lights are connected in square grid)
            queue.offer(id);
        }
    });

    Integer middleIdCandidate = null; // the last time this is updated will be the middle id after top sort
    while (!queue.isEmpty()) {
        int id = queue.poll();
        middleIdCandidate = id;
        Set<Integer> neighbours = graph.get(id);
        for (Integer nei : neighbours) {
            if (graph.get(nei).remove(id)) {
                connectedAmount.put(nei, connectedAmount.get(nei) - 1);
                if (connectedAmount.get(nei) == 2) 
                    queue.offer(nei);
            }
        }
    }
    return middleIdCandidate;
}

List<Integer> part2(List<String> lines) {
    Map<Integer, Set<Integer>> graph = buildGraph(lines);
    Integer size = Math.toIntExact(Math.round(Math.sqrt(graph.size())));
    Integer[][] grid = new Integer[size][size];
    grid[0][0] = graph.keySet() // populate corner with a valid corner ID
                               .stream()
                               .filter(id -> graph.get(id).size() == 2)
                               .findFirst()
                               .orElseThrow();
    
    Set<Integer> isPlaced = new HashSet<>(Set.of(grid[0][0]));
    
    // build grid from top row 
    for (int col = 1; col < size; col++)
        for (Integer id : graph.get(grid[0][col - 1])) {
            if (!isPlaced.contains(id) && graph.get(id).size() <= 3) { // top row will have <= 3 neighbours, valid.
                grid[0][col] = id;
                isPlaced.add(id);
                break;
            }
        }

    // fill in all other rows
    for (int row = 1; row < size; row++) 
        for (int col = 0; col < size; col++) 
            for (Integer id : graph.get(grid[row - 1][col])) 
                if (!isPlaced.contains(id)) {
                    grid[row][col] = id;
                    isPlaced.add(id);
                    break;
                }

    // grid is built, now must rotate or flip to get the correct configuration
    int[][] setCoordinates = {{47, 30}, {29, 59}, {56, 35}}; 
    int want = 2026;
    for (var flipped : List.of(false, true)) {
        if (flipped) {
            Integer[][] mirrored = new Integer[size][size];
            for (int row = 0; row < size; row++)
                for (int col = 0; col < size; col++)
                    mirrored[row][size - 1 - col] = grid[row][col];
            grid = mirrored;
        }
        for (int _rotation = 0; _rotation < 4; _rotation++) {// perform 4 rotations (0, 90, 180, 270)
            Map<Integer, int[]> idCoordinate = new HashMap<>(); 
            for (int row = 0; row < size; row++)
                for (int col = 0; col < size; col++)
                    idCoordinate.put(grid[row][col], new int[]{col, row});

            int[] oneGridCoord = idCoordinate.get(1), oneCoord = setCoordinates[0];
            int[] twoGridCoord = idCoordinate.get(2), twoCoord = setCoordinates[1];
            int[] threeGridCoord = idCoordinate.get(3), threeCoord = setCoordinates[2];
            
            // Can use any two arbitrary points with given coordinates + grid coordinates
            int gridDistance = Math.abs(twoGridCoord[1] - oneGridCoord[1]) + Math.abs(twoGridCoord[0] - oneGridCoord[0]);
            int distance = Math.abs(twoCoord[1] - oneCoord[1]) + Math.abs(twoCoord[0] - oneCoord[0]);
            int scaleFactor = distance / gridDistance;
            
            boolean twoFits = (twoGridCoord[0] - oneGridCoord[0]) * scaleFactor == twoCoord[0] - oneCoord[0] && (twoGridCoord[1] - oneGridCoord[1]) * scaleFactor == twoCoord[1] - oneCoord[1];
            boolean threeFits = (threeGridCoord[0] - oneGridCoord[0]) * scaleFactor == threeCoord[0] - oneCoord[0] && (threeGridCoord[1] - oneGridCoord[1]) * scaleFactor == threeCoord[1] - oneCoord[1];
            if (twoFits && threeFits) {
                int[] wantGridCoord = idCoordinate.get(want);
                List<Integer> wantCoord = new ArrayList<>(List.of(
                    oneCoord[0] + (wantGridCoord[0] - oneGridCoord[0]) * scaleFactor,
                    oneCoord[1] + (wantGridCoord[1] - oneGridCoord[1]) * scaleFactor));
                return wantCoord;
            }
            // rotate 90 degrees for next iteration
            Integer[][] rotated = new Integer[size][size];
            for (int row = 0; row < size; row++)
                for (int col = 0; col < size; col++)
                    rotated[col][size - 1 - row] = grid[row][col];
            grid = rotated;
        }
    }
    return List.of(-1, -1);
}
