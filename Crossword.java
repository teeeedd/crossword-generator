package ru.nikulin.crossword;

import java.util.ArrayList;
import java.util.List;

public class Crossword {

    private final int rows;
    private final int cols;
    private final char[][] cells;
    private final int[][] usage;
    private final List<Placement> placements = new ArrayList<>();

    public Crossword(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.cells = new char[rows][cols];
        this.usage = new int[rows][cols];
    }

    public int rows() {
        return rows;
    }

    public int cols() {
        return cols;
    }

    public char cell(int row, int col) {
        return cells[row][col];
    }

    public List<Placement> placements() {
        return List.copyOf(placements);
    }

    public boolean canPlace(Placement placement, boolean requireIntersection) {
        String word = placement.word();
        if (word == null || word.isEmpty()) {
            return false;
        }
        if (placement.row() < 0 || placement.col() < 0) {
            return false;
        }
        if (placement.endRow() >= rows || placement.endCol() >= cols) {
            return false;
        }

        int intersections = 0;
        int filledInRow = 0;

        for (int i = 0; i < word.length(); i++) {
            int row = placement.row() + (placement.direction() == Direction.VERTICAL ? i : 0);
            int col = placement.col() + (placement.direction() == Direction.HORIZONTAL ? i : 0);
            char letter = word.charAt(i);

            if (cells[row][col] != 0) {
                if (cells[row][col] != letter) {
                    return false;
                }
                intersections++;
                filledInRow++;
                if (filledInRow >= 2) {
                    return false;
                }
            } else {
                filledInRow = 0;
                if (placement.direction() == Direction.HORIZONTAL) {
                    if (row > 0 && cells[row - 1][col] != 0) {
                        return false;
                    }
                    if (row < rows - 1 && cells[row + 1][col] != 0) {
                        return false;
                    }
                } else {
                    if (col > 0 && cells[row][col - 1] != 0) {
                        return false;
                    }
                    if (col < cols - 1 && cells[row][col + 1] != 0) {
                        return false;
                    }
                }
            }
        }

        if (placement.direction() == Direction.HORIZONTAL) {
            if (placement.col() > 0 && cells[placement.row()][placement.col() - 1] != 0) {
                return false;
            }
            if (placement.endCol() < cols - 1 && cells[placement.row()][placement.endCol() + 1] != 0) {
                return false;
            }
        } else {
            if (placement.row() > 0 && cells[placement.row() - 1][placement.col()] != 0) {
                return false;
            }
            if (placement.endRow() < rows - 1 && cells[placement.endRow() + 1][placement.col()] != 0) {
                return false;
            }
        }

        return !requireIntersection || intersections > 0;
    }

    public boolean place(Placement placement) {
        if (!canPlace(placement, !placements.isEmpty())) {
            return false;
        }
        placeUnchecked(placement);
        return true;
    }

    private void placeUnchecked(Placement placement) {
        for (int i = 0; i < placement.word().length(); i++) {
            int row = placement.row() + (placement.direction() == Direction.VERTICAL ? i : 0);
            int col = placement.col() + (placement.direction() == Direction.HORIZONTAL ? i : 0);
            cells[row][col] = placement.word().charAt(i);
            usage[row][col]++;
        }
        placements.add(placement);
    }

    public void remove(Placement placement) {
        for (int i = 0; i < placement.word().length(); i++) {
            int row = placement.row() + (placement.direction() == Direction.VERTICAL ? i : 0);
            int col = placement.col() + (placement.direction() == Direction.HORIZONTAL ? i : 0);
            usage[row][col]--;
            if (usage[row][col] == 0) {
                cells[row][col] = 0;
            }
        }
        placements.remove(placements.size() - 1);
    }

    public int intersections(Placement placement) {
        int count = 0;
        for (int i = 0; i < placement.word().length(); i++) {
            int row = placement.row() + (placement.direction() == Direction.VERTICAL ? i : 0);
            int col = placement.col() + (placement.direction() == Direction.HORIZONTAL ? i : 0);
            if (cells[row][col] != 0) {
                count++;
            }
        }
        return count;
    }

    public List<Placement> findPlacements(String word) {
        List<Placement> result = new ArrayList<>();

        for (Direction direction : Direction.values()) {
            int maxRow = direction == Direction.HORIZONTAL ? rows : rows - word.length() + 1;
            int maxCol = direction == Direction.HORIZONTAL ? cols - word.length() + 1 : cols;

            for (int row = 0; row < maxRow; row++) {
                for (int col = 0; col < maxCol; col++) {
                    Placement placement = new Placement(word, row, col, direction);
                    if (canPlace(placement, true)) {
                        result.add(placement);
                    }
                }
            }
        }

        result.sort((a, b) -> {
            int byIntersections = Integer.compare(intersections(b), intersections(a));
            if (byIntersections != 0) {
                return byIntersections;
            }
            int distanceA = Math.abs(a.row() - rows / 2) + Math.abs(a.col() - cols / 2);
            int distanceB = Math.abs(b.row() - rows / 2) + Math.abs(b.col() - cols / 2);
            return Integer.compare(distanceA, distanceB);
        });

        return result;
    }

    public Crossword copy() {
        Crossword copy = new Crossword(rows, cols);
        for (int row = 0; row < rows; row++) {
            System.arraycopy(cells[row], 0, copy.cells[row], 0, cols);
            System.arraycopy(usage[row], 0, copy.usage[row], 0, cols);
        }
        copy.placements.addAll(placements);
        return copy;
    }

    public Crossword trim() {
        int minRow = rows;
        int maxRow = -1;
        int minCol = cols;
        int maxCol = -1;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (cells[row][col] != 0) {
                    minRow = Math.min(minRow, row);
                    maxRow = Math.max(maxRow, row);
                    minCol = Math.min(minCol, col);
                    maxCol = Math.max(maxCol, col);
                }
            }
        }

        if (maxRow == -1) {
            return this;
        }

        Crossword trimmed = new Crossword(maxRow - minRow + 1, maxCol - minCol + 1);
        for (Placement placement : placements) {
            trimmed.placeUnchecked(new Placement(
                    placement.word(),
                    placement.row() - minRow,
                    placement.col() - minCol,
                    placement.direction()
            ));
        }
        return trimmed;
    }
}

enum Direction {
    HORIZONTAL,
    VERTICAL
}

record Placement(String word, int row, int col, Direction direction) {

    public int endRow() {
        return direction == Direction.HORIZONTAL ? row : row + word.length() - 1;
    }

    public int endCol() {
        return direction == Direction.HORIZONTAL ? col + word.length() - 1 : col;
    }
}
