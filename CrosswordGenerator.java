package ru.nikulin.crossword;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

public class CrosswordGenerator {

    private static final int MIN_WORDS = 5;
    private static final int MAX_NODES = 150000;

    private final int size;
    private final List<String> inputWords;
    private int totalWords;
    private int nodes;
    private Crossword best;

    public CrosswordGenerator(int size, List<String> inputWords) {
        if (size < 5) {
            throw new IllegalArgumentException("Размер сетки должен быть не меньше 5");
        }
        this.size = size;
        this.inputWords = inputWords;
    }

    public Crossword generate() {
        List<String> words = normalize(inputWords);
        if (words.size() < MIN_WORDS) {
            throw new IllegalArgumentException(
                    "Нужно минимум " + MIN_WORDS + " слов длиной не больше " + size
                            + ". Подходящих слов: " + words.size()
            );
        }

        totalWords = words.size();
        best = null;

        for (String first : words) {
            for (Direction direction : Direction.values()) {
                Crossword crossword = new Crossword(size, size);
                Placement firstPlacement = firstPlacement(first, direction);
                if (firstPlacement == null || !crossword.place(firstPlacement)) {
                    continue;
                }

                List<String> remaining = new ArrayList<>(words);
                remaining.remove(first);
                nodes = 0;
                solve(crossword, remaining);

                if (best != null && best.placements().size() == totalWords) {
                    break;
                }
            }
            if (best != null && best.placements().size() == totalWords) {
                break;
            }
        }

        if (best == null || best.placements().size() < MIN_WORDS) {
            throw new IllegalStateException(
                    "Не удалось разместить " + MIN_WORDS + " слов. "
                            + "Попробуйте больший размер сетки или другие слова."
            );
        }

        return best.trim();
    }

    private Placement firstPlacement(String word, Direction direction) {
        if (word.length() > size) {
            return null;
        }
        int row;
        int col;
        if (direction == Direction.HORIZONTAL) {
            row = size / 2;
            col = (size - word.length()) / 2;
        } else {
            row = (size - word.length()) / 2;
            col = size / 2;
        }
        return new Placement(word, row, col, direction);
    }

    private void solve(Crossword crossword, List<String> remaining) {
        if (++nodes > MAX_NODES) {
            return;
        }

        int placed = crossword.placements().size();
        if (best == null || placed > best.placements().size()) {
            best = crossword.copy();
        }

        if (remaining.isEmpty()) {
            return;
        }

        int bestSize = best == null ? 0 : best.placements().size();
        if (placed + remaining.size() <= bestSize) {
            return;
        }

        String word = remaining.get(0);
        List<String> rest = remaining.subList(1, remaining.size());

        for (Placement placement : crossword.findPlacements(word)) {
            if (!crossword.place(placement)) {
                continue;
            }
            solve(crossword, rest);
            crossword.remove(placement);

            if (best != null && best.placements().size() == totalWords) {
                return;
            }
        }

        solve(crossword, rest);
    }

    private List<String> normalize(List<String> words) {
        if (words == null) {
            return List.of();
        }
        return words.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(word -> !word.isEmpty())
                .map(word -> word.toUpperCase(Locale.ROOT).replace('Ё', 'Е'))
                .filter(word -> word.length() >= 2 && word.length() <= size)
                .distinct()
                .sorted(Comparator.comparingInt(String::length).reversed())
                .collect(Collectors.toList());
    }
}
