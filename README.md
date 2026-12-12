# Lossless Text Compressor & Decompressor

**Author:** Gulzar Abdynazarova
**Language:** Java

- Presentation: https://docs.google.com/presentation/d/1SaRS5c9BlAs6YLxBdkgr7ljEQzwIvLV9jeUhXqaafs8/edit?usp=sharing
- Video demo: https://youtu.be/xlSY_ft8x-s?si=_LkXGZZjyzsrS89p

## 1. Overview

The program compresses a text file using **Run-Length Encoding (RLE)** and restores it back
to the exact original text (lossless). Every group of equal characters in a row is replaced by `<count><character>`.

```
AAAAABBBCCDAA  ->  5A3B2C1D2A
```

Main features:
- Compression and decompression using files (`input/` -> `output/`)
- Digits and backslash are escaped, so numbers in the text are never confused with counts
- Multi-digit counts (`12W`) and multi-line text
- Statistics: original size, compressed size, space saved in %
- Warning when compression makes the file bigger (`abcdef` -> `1a1b1c1d1e1f`)
- Corrupted file detection with a clear error message (no crash)

## 2. Project structure

```
TextCompressor/
├── src/
│   ├── Main.java          # all program functions + menu
│   └── TestRunner.java    # runs all tests from the tests/ folder
├── input/raw_input.txt    # text to compress
├── output/                # compressed.txt, restored.txt, stats_output.txt
├── tests/                 # 19 tests (c01..c10, d01..d09), each has _input and _expected files
├── screenshots/
└── README.md
```

## 3. How to run

1. Open the project in IntelliJ IDEA.
2. Run `Main.java` and choose a mode:
   - `1` - compress `input/raw_input.txt` -> `output/compressed.txt` + `output/stats_output.txt`
   - `2` - decompress `output/compressed.txt` -> `output/restored.txt`
3. Run `TestRunner.java` to run all tests.

## 4. Algorithms and data structures

**Compression (RLE).** One pass through each line. Count how many times the current character
repeats, then write `<count><character>`.

**Escaping.** Digits (0-9) and `\` are written with a backslash before them:

| Original | Compressed | Why |
|---|---|---|
| `1000` | `1\13\0` | one `1` and three `0` |
| `\\\` | `3\\` | three backslashes |

**Decompression.** For every line:
1. Read all digits - this is the count (can be many digits, like `12`).
2. Read the next character. If it is `\`, take the character after it as a normal character.
3. Repeat the character `count` times.

**Multi-line text.** The text is split by `\n`. Each line is compressed separately and line breaks are kept as they are.

**Corrupted file detection.** The decompressor stops with a clear message if it finds:
- a letter without a count (`ABC`)
- a count without a character at the end (`5A3`)
- a backslash at the end of a line (`5\`)
- a wrong escape (`3\x`)
- count `0` or too big count

**Data structures:** `String` and `String[]` (the lines of the text).

## 5. Functions (13)

| Function | What it does |
|---|---|
| `readFile` | reads a file into a string |
| `writeFile` | writes a string into a file |
| `compress` | compresses the whole text line by line |
| `compressLine` | compresses one line (counts equal characters) |
| `escapeChar` | adds `\` before a digit or `\` |
| `isDigit` | checks if a character is 0-9 |
| `decompress` | restores the whole text line by line |
| `decompressLine` | restores one line and checks for errors |
| `calculatePercent` | percent of saved space |
| `buildReport` | creates the statistics report |
| `runCompression` | mode A (compress + report) |
| `runDecompression` | mode B (decompress or show error) |
| `main` | menu |

## 6. Tests

19 tests in the `tests/` folder. Names starting with `c` test compression, with `d` test decompression.
Compression tests also check that decompression returns the exact original.

| Test | What it checks |
|---|---|
| c01 | basic text `AAAAABBBCCDAA` |
| c02 | multi-line text with `Room 1000` (the example from the task) |
| c03 | one character |
| c04 | empty file |
| c05 | only digits (`111007`) |
| c06 | backslashes |
| c07 | 150 equal characters (multi-digit count) |
| c08 | no repeats `abcdef` (file becomes bigger) |
| c09 | spaces and special characters |
| c10 | empty lines and a line break at the end |
| d01 | restore the example from the task |
| d02 | multi-digit count `12W1B` |
| d03 | escaped digits `1\13\0` -> `1000` |
| d04 | escaped backslash |
| d05 | corrupted: `ABC` |
| d06 | corrupted: `5A3` |
| d07 | corrupted: `5\` |
| d08 | corrupted: wrong escape `3\x` |
| d09 | corrupted: count `0` |

Result: **Passed: 19 / 19**

## 7. Example output

```
=== COMPRESSION REPORT ===
Input File:       raw_input.txt (52 chars)
Output File:      compressed.txt (36 chars)
Space Saved:      16 chars (30.77%)
Status:           SUCCESS
```

Text without repeats:

```
=== COMPRESSION REPORT ===
Input File:       raw_input.txt (6 chars)
Output File:      compressed.txt (12 chars)
Space Saved:      -6 chars (-100.00%)
Status:           WARNING - compression made the file BIGGER
```

Corrupted file:

```
ERROR: Line 1, position 1: 'A' has no count before it
```

## 8. Screenshots

![Compression](screenshots/compression.png)
![Decompression](screenshots/decompression.png)
![Tests](screenshots/tests.png)

## 9. Challenges

- Digits in the text looked like counts (`1000`). Solved with the backslash escape.
- Counts with many digits (`12W`, `150X`). The decompressor reads digits in a loop until the character.
- Multi-line files. Each line is processed separately so line breaks are not lost.
- Corrupted input. Every parsing step checks what comes next and shows a clear message.

## 10. Possible improvements

- Compress binary files
- Try Huffman coding for text with few repeats
- Choose file names from the command line
