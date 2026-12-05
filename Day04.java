import java.nio.file.*;
import java.util.*;

void main(String[] args) throws Exception {
    // Run with: java Day04.java          (real input)
    //           java Day04.java sample   (sample input)
    String name = args.length > 0 && args[0].equals("sample") ? "day04-sample" : "day04";
    List<String> lines = Files.readAllLines(Path.of("inputs/" + name + ".txt"));

    IO.println("Part 1: " + part1(lines));
    IO.println("Part 2: " + part2(lines));
}

int minInstructionsPerBarcode(String barcode) {
    int length = barcode.length();
    for (int period = 1; period <= length; period++) {
        String instructions = makeInstructions(barcode, period);
        String barcodeGuess = repeatAndCut(instructions, length);
        if (matches(barcode, barcodeGuess))
            return period;
    }
    return length;
}

String makeInstructions(String barcode, int period) {
    int length = barcode.length();
    char[] instructions = new char[period];
    boolean[] isSet = new boolean[period];

    for (int i = 0; i < length; i++) {
        char ch = barcode.charAt(i);
        if (ch != '?' && !isSet[i % period]) {
            instructions[i % period] = ch;
            isSet[i % period] = true;
        }
    }
    return new String(instructions);
}

String repeatAndCut(String instructions, int length) {
    int instructionLength = instructions.length();
    return instructions.repeat(length / instructionLength + 1).substring(0, length);
}

boolean matches(String barcode, String barcodeGuess) {
    int length = barcode.length();
    for (int i = 0; i < length; i++) {
        char ch = barcode.charAt(i);
        char guessCh = barcodeGuess.charAt(i);
        if (ch != '?' && ch != guessCh)
            return false;
    }
    return true;
}

int part1(List<String> lines) {
    int totalRequiredInstructions = 0;
    for (String barcode : lines) 
        totalRequiredInstructions += minInstructionsPerBarcode(barcode);
    return totalRequiredInstructions;
}

long part2(List<String> lines) {
    String barcode = String.join("", lines);
    return minInstructionsPerBarcode(barcode);
}
