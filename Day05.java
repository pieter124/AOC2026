import java.nio.file.*;
import java.util.*;

void main(String[] args) throws Exception {
    // Run with: java Day05.java          (real input)
    //           java Day05.java sample   (sample input)
    String name = args.length > 0 && args[0].equals("sample") ? "day05-sample" : "day05";
    String lines = Files.readString(Path.of("inputs/" + name + ".txt"));

    IO.println("Part 1: " + part1(lines));
    IO.println("Part 2: " + part2(lines));
}

long part1(String line) {
    List<String> operations = Arrays.asList(line.replace("[", "").replace("]", "").split(" "));
    Set<Integer> uniqueValues = new HashSet<>(); uniqueValues.add(0);
    for (int i = 0; i < 3; i++) {
        Set<Integer> nextValues = new HashSet<>(uniqueValues);
        for (Integer value : uniqueValues) {
            for (String op : operations) {
                if (op.equals("bksp")) {
                    nextValues.add(value / 10);
                } else if (op.equals("oct")) {
                    nextValues.add(Integer.parseInt(Integer.toOctalString(value)));
                } else if (op.contains("->")) {
                    int positionOfArrow = op.indexOf("->");
                    String from = op.substring(0, positionOfArrow);
                    String to = op.substring(positionOfArrow + 2);
                    String replaced = Integer.toString(value).replace(from, to);
                    nextValues.add(Integer.parseInt(replaced)); 
                } else if (op.contains("*")) {
                    Integer multiplier = Integer.parseInt(op.substring(1));
                    nextValues.add(value * multiplier);
                } else if (op.contains("/")) {
                    Integer divisor = Integer.parseInt(op.substring(1));
                    nextValues.add(value / divisor);
                } else { // just a literal
                    nextValues.add(Integer.parseInt(Integer.toString(value) + op));
                }
            }
        }
        uniqueValues = nextValues;
    }
    return uniqueValues.stream().mapToLong(Integer::longValue).sum();
}

long part2(String line) {
    List<String> operations = Arrays.asList(line.replace("[", "").replace("]", "").split(" "));
    Set<Integer> uniqueValues = new HashSet<>(); uniqueValues.add(0);
    while (true) {
        Set<Integer> nextValues = new HashSet<>(uniqueValues);
        for (Integer value : uniqueValues) {
            for (String op : operations) {
                if (op.equals("bksp")) {
                    nextValues.add(value / 10);
                } else if (op.equals("oct")) {
                    Integer octalRepresentation = Integer.parseInt(Integer.toOctalString(value));
                    if (octalRepresentation < 10_000)
                        nextValues.add(octalRepresentation);
                } else if (op.contains("->")) {
                    int positionOfArrow = op.indexOf("->");
                    String from = op.substring(0, positionOfArrow);
                    String to = op.substring(positionOfArrow + 2);
                    String replaced = Integer.toString(value).replace(from, to);
                    nextValues.add(Integer.parseInt(replaced)); 
                } else if (op.contains("*")) {
                    Integer multiplier = Integer.parseInt(op.substring(1));
                    Integer nextValue = value * multiplier;
                    if (nextValue < 10_000)
                        nextValues.add(value * multiplier);
                } else if (op.contains("/")) {
                    Integer divisor = Integer.parseInt(op.substring(1));
                    nextValues.add(value / divisor);
                } else { // just a literal
                    Integer nextValue = Integer.parseInt(Integer.toString(value) + op);
                    if (nextValue < 10_000) 
                        nextValues.add(nextValue);
                }
            }
        }
        if (uniqueValues.equals(nextValues)) {
            break; // found all unique numbers
        }
        uniqueValues = nextValues;
    }
    return uniqueValues.stream().mapToLong(Integer::longValue).sum();
}
