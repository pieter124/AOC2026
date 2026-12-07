import java.nio.file.*;
import java.util.*;
import org.apache.commons.math3.linear.*;

void main(String[] args) throws Exception {
    // Run with: java Day07.java          (real input)
    //           java Day07.java sample   (sample input)
    String name = args.length > 0 && args[0].equals("sample") ? "day07-sample" : "day07";
    List<String> lines = Files.readAllLines(Path.of("inputs/" + name + ".txt"));

    IO.println("Part 1: " + part1(lines));
    IO.println("Part 2: " + part2(lines));
}

Map<String, int[]> buildCoordMap(List<String> lines) {
    Map<String, Set<String>> connectedMap = new HashMap<>(); // place -> places waiting on it
    Map<String, Integer> sizeMap = new HashMap<>();      
    Map<String, int[]> coordinateMap = new HashMap<>();
    Map<String, String> lineMap = new HashMap<>();
    Queue<String> queue = new ArrayDeque<>();

    // Get places that are absolutely placed already.
    List<String> alreadyPlaced = lines.stream()
                                      .filter(line -> line.contains("at")) 
                                      .toList();
    for (String line : alreadyPlaced) {
        List<String> formatted = List.of(line.split(" "));
        String placeName = formatted.getFirst();
        lineMap.put(placeName, line);
        queue.offer(placeName);
    }

    List<String> notAlreadyPlaced = lines.stream()
                                         .filter(line -> !line.contains("at"))
                                         .toList();

    for (String line : notAlreadyPlaced) {
        List<String> formatted = List.of(line.split(" "));
        String placeName = formatted.getFirst();
        if (lineMap.containsKey(placeName)) 
            continue;

        if (formatted.contains("from")) {
            String fromName = formatted.getLast();

            connectedMap.computeIfAbsent(fromName, k -> new HashSet<>()).add(placeName); 
            sizeMap.put(placeName, 1); 
        } else if (formatted.contains("between")) {
            String firstPlace = formatted.get(3);
            String lastPlace = formatted.getLast();

            connectedMap.computeIfAbsent(firstPlace, k -> new HashSet<>()).add(placeName);
            connectedMap.computeIfAbsent(lastPlace, k -> new HashSet<>()).add(placeName);
            sizeMap.put(placeName, 2);
        }
        lineMap.put(placeName, line);
    }

    while (!queue.isEmpty()) {
        String placeName = queue.poll();
        List<String> formattedLine = List.of(lineMap.get(placeName).split(" "));

        // Calculate coordinate
        if (formattedLine.contains("at")) {
            String rawCoords = formattedLine.getLast();
            int commaPosition = rawCoords.indexOf(",");

            int x = Integer.parseInt(rawCoords.substring(0, commaPosition));
            int y = Integer.parseInt(rawCoords.substring(commaPosition + 1));

            coordinateMap.put(placeName, new int[]{x, y});
        } else if (formattedLine.contains("from")) {
            String fromPlaceName = formattedLine.getLast();
            int[] from = coordinateMap.get(fromPlaceName);

            String rawDeltas = formattedLine.get(2);
            int commaPosition = rawDeltas.indexOf(",");

            int dx = Integer.parseInt(rawDeltas.substring(0, commaPosition));
            int dy = Integer.parseInt(rawDeltas.substring(commaPosition + 1));

            coordinateMap.put(placeName, new int[]{from[0] + dx, from[1] + dy});
        } else if (formattedLine.contains("between")) {
            String firstPlaceName = formattedLine.get(3);
            String lastPlaceName = formattedLine.getLast();
            int[] first = coordinateMap.get(firstPlaceName);
            int[] last = coordinateMap.get(lastPlaceName);

            int midX = (first[0] + last[0]) / 2;
            int midY = (first[1] + last[1]) / 2;

            coordinateMap.put(placeName, new int[]{midX, midY});
        }

        // do kahns
        for (String next : connectedMap.getOrDefault(placeName, Set.of())) {
            sizeMap.put(next, sizeMap.get(next) - 1);
            if (sizeMap.get(next) == 0) {
                queue.offer(next);
            }
        }
    }

    return coordinateMap;
}

List<Integer> part1(List<String> lines) {    
    int[] targetCoords = buildCoordMap(lines).get("SHOVEL");
    return List.of(targetCoords[0], targetCoords[1]);
}

List<Integer> part2(List<String> lines) { // GAUSSIAN ELIM, AI ASSISTED...
    // Give every place its own column
    Map<String, Integer> columnMap = new HashMap<>();
    for (String line : lines) {
        List<String> formattedLine = List.of(line.split(" "));

        columnMap.putIfAbsent(formattedLine.getFirst(), columnMap.size());
        if (!formattedLine.contains("at"))
            columnMap.putIfAbsent(formattedLine.getLast(), columnMap.size());
        if (formattedLine.contains("between"))
            columnMap.putIfAbsent(formattedLine.get(3), columnMap.size());
    }

    // Each line is one equation: places * coordinates = totals
    RealMatrix places = new Array2DRowRealMatrix(lines.size(), columnMap.size());
    RealMatrix totals = new Array2DRowRealMatrix(lines.size(), 2);

    for (int row = 0; row < lines.size(); row++) {
        List<String> formattedLine = List.of(lines.get(row).split(" "));
        int placeColumn = columnMap.get(formattedLine.getFirst());

        if (formattedLine.contains("at")) { // place = x,y
            String[] coords = formattedLine.getLast().split(",");

            places.setEntry(row, placeColumn, 1);
            totals.setEntry(row, 0, Integer.parseInt(coords[0]));
            totals.setEntry(row, 1, Integer.parseInt(coords[1]));
        } else if (formattedLine.contains("from")) { // place - from = dx,dy
            int fromColumn = columnMap.get(formattedLine.getLast());
            String[] deltas = formattedLine.get(2).split(",");

            places.setEntry(row, placeColumn, 1);
            places.setEntry(row, fromColumn, -1);
            totals.setEntry(row, 0, Integer.parseInt(deltas[0]));
            totals.setEntry(row, 1, Integer.parseInt(deltas[1]));
        } else if (formattedLine.contains("between")) { // 2 * place - first - last = 0
            int firstColumn = columnMap.get(formattedLine.get(3));
            int lastColumn = columnMap.get(formattedLine.getLast());

            places.setEntry(row, placeColumn, 2);
            places.setEntry(row, firstColumn, -1);
            places.setEntry(row, lastColumn, -1);
        }
    }

    RealMatrix solution = new SingularValueDecomposition(places).getSolver().solve(totals);

    int targetRow = columnMap.get("X");
    int x = (int) solution.getEntry(targetRow, 0);
    int y = (int) solution.getEntry(targetRow, 1);
    return List.of(x, y);
}