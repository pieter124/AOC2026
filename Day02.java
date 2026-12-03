import java.nio.file.*;
import java.util.*;

void main(String[] args) throws Exception {
    // Run with: java Day02.java          (real input)
    //           java Day02.java sample   (sample input)
    String name = args.length > 0 && args[0].equals("sample") ? "day02-sample" : "day02";
    List<String> lines = Files.readAllLines(Path.of("inputs/" + name + ".txt"));

    IO.println("Part 1: " + part1(lines));
    IO.println("Part 2: " + part2(lines));
}

int part1(List<String> lines) {
    String colours = "roygbv";
    String robotProgram = lines.get(0);
    int distanceTravelled = 0;

    // r o y g b v
    // 0 1 2 3 4 5

    int currentColour = 0; 
    for (char ch : robotProgram.toCharArray()) {
        int nextColour = colours.indexOf(ch);
        int steps = nextColour - currentColour;
        if (steps <= 0) {
            steps += 6;
        }
        distanceTravelled += steps;
        currentColour = nextColour;
    }
    return distanceTravelled;
}

int part2(List<String> lines) {
    String colours = "roygbv";
    String bestOrder = "rvbgyo";
    String robotProgram = lines.get(0);

    int[] remaining = new int[6];
    for (char ch : robotProgram.toCharArray()) {
        remaining[colours.indexOf(ch)]++;
    }

    int distanceTravelled = 0;
    int currentColour = 0;
    for (char ch : bestOrder.toCharArray()) {
        int nextColour = colours.indexOf(ch);
        int count = remaining[nextColour];
        if (count == 0) {
            continue;
        }
        int steps = nextColour - currentColour;
        if (steps <= 0) {
            steps += 6;
        }
        distanceTravelled += steps + 6 * (count - 1);
        currentColour = nextColour;
    }
    return distanceTravelled;
}

