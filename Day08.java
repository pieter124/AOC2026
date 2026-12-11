import java.nio.file.*;
import java.util.*;

void main(String[] args) throws Exception {
    // Run with: java Day08.java          (real input)
    //           java Day08.java sample   (sample input)
    String name = args.length > 0 && args[0].equals("sample") ? "day08-sample" : "day08";
    List<String> lines = Files.readAllLines(Path.of("inputs/" + name + ".txt"));

    IO.println("Part 1: " + part1(lines));
    IO.println("Part 2: " + part2(lines));
}

String part1(List<String> lines) {
    String seed = List.of(lines.getFirst().split(" ")).getLast();
    int passwordStart = Integer.parseInt(List.of(lines.get(1).split(" ")).getLast());
    int passwordLength = Integer.parseInt(List.of(lines.get(2).split(" ")).getLast());

    for (int N = 1; seed.length() < passwordStart + passwordLength; N++)
        seed = seed + new StringBuilder(seed.substring(N - 1, N - 1 + N)).reverse().toString();

    return seed.substring(passwordStart - 1, passwordStart - 1 + passwordLength);
}

long start(long N, long len) {
    return len + N*(N-1)/2;
}

char charAt(String seed, long p) {
    long len = seed.length();
    if (p < len)
        return seed.charAt((int) p);

    long N = (long) Math.sqrt(2 * p - 2 * len); // derived from (N * (N - 1)) / 2 + len = p and approximated
    while (start(N + 1, len) <= p)
        N++;
    long k = p - start(N, len);
    long source = 2*N - 2 - k;
    return charAt(seed, source);
}

String part2(List<String> lines) {
    String seed = List.of(lines.getFirst().split(" ")).getLast();
    long passwordStart = Integer.parseInt(List.of(lines.get(1).split(" ")).getLast()) + 100_000_000_000_000L;
    int passwordLength = Integer.parseInt(List.of(lines.get(2).split(" ")).getLast());

    String code = "";
    for (long i = passwordStart - 1; i < passwordStart + passwordLength - 1; i++) 
        code += charAt(seed, i); 

    return code;
}
