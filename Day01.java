import java.nio.file.*;
import java.util.*;

void main(String[] args) throws Exception {
    // Run with: java Day01.java          (real input)
    //           java Day01.java sample   (sample input)
    String name = args.length > 0 && args[0].equals("sample") ? "day01-sample" : "day01";
    List<String> lines = Files.readAllLines(Path.of("inputs/" + name + ".txt"));

    //IO.println("Part 1: " + part1(lines));
    //IO.println("Part 2: " + part2(lines));

    
}

long part1(List<String> lines) {
    HashMap<String, Integer> freq = new HashMap<>();
    
    for (String line : lines) {
        String id = line.strip();
        if (id.isEmpty())
            continue;
        freq.put(id, freq.getOrDefault(id, 0) + 1);
    }

    long product = 1;
    for (int i = 0; i < 3; ++i) {
        String mostFrequent = null;
        for (var entry: freq.entrySet()) {
            if (entry.getValue() > freq.getOrDefault(mostFrequent, 0)) {
                mostFrequent = entry.getKey();
            }
        }
        product *= Long.parseLong(mostFrequent);
        freq.remove(mostFrequent);
    }
    return product;


}

long part2(List<String> lines) {
        HashMap<String, Integer> freq = new HashMap<>();
    
    for (String line : lines) {
        String id = line.strip();
        if (id.isEmpty())
            continue;
        freq.put(id, freq.getOrDefault(id, 0) + 1);
    }

    long product = 1;
    for (int i = 0; i < 3; ++i) {
        String mostFrequent = null;
        for (var entry: freq.entrySet()) {
            if (entry.getValue() < freq.getOrDefault(mostFrequent, Integer.MAX_VALUE)) {
                mostFrequent = entry.getKey();
            }
        }
        product *= Long.parseLong(mostFrequent);
        freq.remove(mostFrequent);
    }
    return product;
}
