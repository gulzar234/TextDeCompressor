import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {

    public static String readFile(String path) throws IOException {
        return Files.readString(Paths.get(path));
    }

    public static void writeFile(String path, String text) throws IOException {
        Files.writeString(Paths.get(path), text);
    }

    public static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    // digits and backslash get a backslash before them
    public static String escapeChar(char c) {
        if (isDigit(c) || c == '\\') {
            return "\\" + c;
        }
        return "" + c;
    }

    // "AAAB" -> "3A1B"
    public static String compressLine(String line) {
        String result = "";
        int i = 0;
        while (i < line.length()) {
            char c = line.charAt(i);
            int count = 0;
            while (i < line.length() && line.charAt(i) == c) {
                count++;
                i++;
            }
            result = result + count + escapeChar(c);
        }
        return result;
    }

    // every line is compressed separately, line breaks stay
    public static String compress(String text) {
        String[] lines = text.split("\n", -1);
        String result = "";
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                result = result + "\n";
            }
            result = result + compressLine(lines[i]);
        }
        return result;
    }

    // "3A1B" -> "AAAB", throws an error if the line is corrupted
    public static String decompressLine(String line, int lineNumber) {
        String where = "Line " + lineNumber;
        String result = "";
        int i = 0;
        while (i < line.length()) {
            // read the count
            if (!isDigit(line.charAt(i))) {
                throw new IllegalArgumentException(where + ", position " + (i + 1)
                        + ": '" + line.charAt(i) + "' has no count before it");
            }
            int start = i;
            int count = 0;
            while (i < line.length() && isDigit(line.charAt(i))) {
                count = count * 10 + (line.charAt(i) - '0');
                if (count > 999999) {
                    throw new IllegalArgumentException(where + ": count must be from 1 to 999999");
                }
                i++;
            }
            if (i >= line.length()) {
                throw new IllegalArgumentException(where + ": incomplete count '"
                        + line.substring(start, i) + "' at end of line");
            }
            if (count == 0) {
                throw new IllegalArgumentException(where + ": count must be from 1 to 999999");
            }

            // read the character (after a backslash it must be a digit or a backslash)
            char c = line.charAt(i);
            if (c == '\\') {
                i++;
                if (i >= line.length()) {
                    throw new IllegalArgumentException(where + ": '\\' at end of line has no character after it");
                }
                c = line.charAt(i);
                if (!isDigit(c) && c != '\\') {
                    throw new IllegalArgumentException(where + ", position " + (i + 1)
                            + ": wrong escape '\\" + c + "'");
                }
            }
            i++;

            // repeat the character
            for (int k = 0; k < count; k++) {
                result = result + c;
            }
        }
        return result;
    }

    public static String decompress(String compressed) {
        String[] lines = compressed.split("\n", -1);
        String result = "";
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                result = result + "\n";
            }
            result = result + decompressLine(lines[i], i + 1);
        }
        return result;
    }

    public static double calculatePercent(int originalSize, int compressedSize) {
        if (originalSize == 0) {
            return 0;
        }
        return (originalSize - compressedSize) * 100.0 / originalSize;
    }

    public static String buildReport(String inputName, int originalSize,
                                     String outputName, int compressedSize) {
        String status = "SUCCESS";
        if (compressedSize > originalSize) {
            status = "WARNING - compression made the file BIGGER";
        }
        double percent = calculatePercent(originalSize, compressedSize);
        return "=== COMPRESSION REPORT ===\n"
                + "Input File:       " + inputName + " (" + originalSize + " chars)\n"
                + "Output File:      " + outputName + " (" + compressedSize + " chars)\n"
                + "Space Saved:      " + (originalSize - compressedSize) + " chars ("
                + String.format(java.util.Locale.US, "%.2f", percent) + "%)\n"
                + "Status:           " + status + "\n";
    }

    public static void runCompression() throws IOException {
        String original = readFile("input/raw_input.txt");
        String compressed = compress(original);
        writeFile("output/compressed.txt", compressed);
        String report = buildReport("raw_input.txt", original.length(),
                "compressed.txt", compressed.length());
        writeFile("output/stats_output.txt", report);
        System.out.println(report);
    }

    public static void runDecompression() throws IOException {
        String compressed = readFile("output/compressed.txt");
        try {
            writeFile("output/restored.txt", decompress(compressed));
            System.out.println("Done. Restored text saved to output/restored.txt");
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        System.out.println("1 - Compress");
        System.out.println("2 - Decompress");
        System.out.print("Choose mode: ");
        String choice = scanner.nextLine().trim();
        if (choice.equals("1")) {
            runCompression();
        } else if (choice.equals("2")) {
            runDecompression();
        } else {
            System.out.println("Please enter 1 or 2.");
        }
    }
}
