package ru.nikulin.crossword;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        try {
            Path inputPath = Path.of(args.length > 0 ? args[0] : "words.json");
            if (!Files.exists(inputPath)) {
                throw new IllegalArgumentException("Файл не найден: " + inputPath.toAbsolutePath());
            }

            String json = Files.readString(inputPath, StandardCharsets.UTF_8);
            InputData input = new Gson().fromJson(json, InputData.class);

            if (input == null || input.words == null || input.words.isEmpty()) {
                throw new IllegalArgumentException("В файле нет поля words");
            }
            if (input.size != 5 && input.size != 7 && input.size != 9 && input.size != 11) {
                throw new IllegalArgumentException("size должен быть 5, 7, 9 или 11");
            }

            CrosswordGenerator generator = new CrosswordGenerator(input.size, input.words);
            Crossword crossword = generator.generate();

            print(crossword, input.words.size());

            OutputData output = toOutput(crossword, input.words.size());
            writeJson(output, "result.json");

            System.out.println();
            System.out.println("Готово. Результат сохранён в result.json");
        } catch (Exception exception) {
            System.err.println("Ошибка: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static void print(Crossword crossword, int inputWords) {
        int skipped = inputWords - crossword.placements().size();

        System.out.printf("Сетка %d x %d%n", crossword.rows(), crossword.cols());
        System.out.printf("Размещено слов: %d из %d", crossword.placements().size(), inputWords);
        if (skipped > 0) {
            System.out.printf(" (пропущено: %d)", skipped);
        }
        System.out.println();
        System.out.println();

        System.out.print("     ");
        for (int col = 0; col < crossword.cols(); col++) {
            System.out.printf("%2d ", col + 1);
        }
        System.out.println();

        for (int row = 0; row < crossword.rows(); row++) {
            System.out.printf("%2d   ", row + 1);
            for (int col = 0; col < crossword.cols(); col++) {
                char letter = crossword.cell(row, col);
                System.out.print(letter == 0 ? " . " : " " + letter + " ");
            }
            System.out.println();
        }

        System.out.println();
        System.out.println("Слова:");
        for (Placement placement : crossword.placements()) {
            System.out.printf(
                    "  %-12s (%d,%d) -> (%d,%d)  %s%n",
                    placement.word(),
                    placement.row() + 1,
                    placement.col() + 1,
                    placement.endRow() + 1,
                    placement.endCol() + 1,
                    placement.direction() == Direction.HORIZONTAL ? "горизонтально" : "вертикально"
            );
        }
    }

    private static OutputData toOutput(Crossword crossword, int inputWords) {
        OutputData output = new OutputData();
        output.rows = crossword.rows();
        output.cols = crossword.cols();
        output.inputWords = inputWords;
        output.placedWords = crossword.placements().size();
        output.grid = new ArrayList<>();
        output.words = new ArrayList<>();

        for (int row = 0; row < crossword.rows(); row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < crossword.cols(); col++) {
                char letter = crossword.cell(row, col);
                line.append(letter == 0 ? '.' : letter);
            }
            output.grid.add(line.toString());
        }

        for (Placement placement : crossword.placements()) {
            WordResult word = new WordResult();
            word.word = placement.word();
            word.row = placement.row() + 1;
            word.col = placement.col() + 1;
            word.endRow = placement.endRow() + 1;
            word.endCol = placement.endCol() + 1;
            word.length = placement.word().length();
            word.direction = placement.direction().name();
            output.words.add(word);
        }

        return output;
    }

    private static void writeJson(OutputData output, String fileName) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Files.writeString(Path.of(fileName), gson.toJson(output), StandardCharsets.UTF_8);
    }

    public static class InputData {
        public int size;
        public List<String> words;
    }

    public static class OutputData {
        public int rows;
        public int cols;
        public int inputWords;
        public int placedWords;
        public List<String> grid;
        public List<WordResult> words;
    }

    public static class WordResult {
        public String word;
        public int row;
        public int col;
        public int endRow;
        public int endCol;
        public int length;
        public String direction;
    }
}
