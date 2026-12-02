import java.nio.file.*;
import java.util.*;

void main(String[] args) throws Exception {
    // Run with: java Day11.java          (real input)
    //           java Day11.java sample   (sample input)
    String name = args.length > 0 && args[0].equals("sample") ? "day11-sample" : "day11";
    List<String> lines = Files.readAllLines(Path.of("inputs/" + name + ".txt"));

    IO.println("Part 1: " + part1(lines));
    IO.println("Part 2: " + part2(lines));
}

long part1(List<String> lines) {
    return 0;
}

long part2(List<String> lines) {
    return 0;
}
