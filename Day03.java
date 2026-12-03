import java.nio.file.*;
import java.util.*;

void main(String[] args) throws Exception {
    // Run with: java Day03.java          (real input)
    //           java Day03.java sample   (sample input)
    String name = args.length > 0 && args[0].equals("sample") ? "day03-sample" : "day03";
    List<String> lines = Files.readAllLines(Path.of("inputs/" + name + ".txt"));

    IO.println("Part 1: " + part1(lines));
    IO.println("Part 2: " + part2(lines));
}

boolean isTree(List<String> lines, int row, int col)
{
    int n = lines.size();
    return row >= 0 && row < n && col >= 0 && col < n && lines.get(row).charAt(col) == '#';
}

int part1(List<String> lines) {
    int n = lines.size();
    int totalSquares = 0;
    for (int startRow = 0; startRow < n; startRow++) 
        for (int startCol = 0; startCol < n; startCol++) {
            if (!isTree(lines, startRow, startCol))
                continue;

            for (int multiplier = 1; multiplier < n + 1; multiplier++) { // breaks when out of bounds for square is reached.
                int bottomLeftRow = startRow + (1 * multiplier), bottomLeftCol = startCol; // Bottom left
                int topRightRow = startRow, topRightCol = startCol + (1 * multiplier) ; // Top right                
                int bottomRightRow = bottomLeftRow, bottomRightCol = topRightCol; // Bottom right

                if(isTree(lines, bottomLeftRow, bottomLeftCol) 
                 && isTree(lines, topRightRow, topRightCol)
                 && isTree(lines, bottomRightRow, bottomRightCol))
                    totalSquares += 1;
            }
        }
    return totalSquares;
}


int part2(List<String> lines) {
    int n = lines.size();
    int totalSquares = 0;
    for (int startRow = 0; startRow < n; startRow++) 
        for (int startCol = 0; startCol < n; startCol++) {
            if (!isTree(lines, startRow, startCol))
                continue;
            for (int dx = 1; dx < n; dx++)
                for (int dy = 0; dy < n; dy++) {
                    if (isTree(lines, startRow + dx, startCol + dy)
                     && isTree(lines, startRow + dy, startCol - dx)
                     && isTree(lines, startRow + dy + dx, startCol -dx + dy))
                        totalSquares += 1;
        }
    }
    return totalSquares;
}
