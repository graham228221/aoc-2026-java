package main.java;

import java.util.List;

import javax.swing.SwingUtilities;

import main.java.utils.InputFile;

public class Day3 {
    static final Boolean TEST_MODE = false;
    static final Integer DAY = 3;
    static final String TREE_SYMBOL = "#";

    static final Boolean PART2 = true;

    public static void main(String[] args) {


        String[][] map = getMap();

        Integer treeSquareCount = 0;

        List<Tree> trees = new java.util.ArrayList<>();

        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                if (map[y][x].equals(TREE_SYMBOL)) {
                    trees.add(new Tree(x, y));
                }
            }
        }

        System.out.println("Total trees found: " + trees.size());

        for (Tree potentialTopLeft : trees) {
            System.out.println("Tree at (" + potentialTopLeft.x + ", " + potentialTopLeft.y + ")");
            List<Tree> potentialTopRights = PART2 ? trees.stream()
                .filter(other -> other.y >= potentialTopLeft.y && other.x > potentialTopLeft.x)
                .toList() : 
                trees.stream()
                .filter(other -> other.y == potentialTopLeft.y && other.x > potentialTopLeft.x)
                .toList();
            
            for (Tree potentialTopRight : potentialTopRights) {
                Integer xDistance = potentialTopRight.x - potentialTopLeft.x;
                Integer yDistance = potentialTopRight.y - potentialTopLeft.y;

                Integer bottomLeftX = PART2 ? potentialTopLeft.x - yDistance : potentialTopLeft.x;
                Integer bottomLeftY = PART2 ? potentialTopLeft.y + xDistance : potentialTopLeft.y + xDistance;
                Integer bottomRightX = PART2 ? potentialTopRight.x - yDistance : potentialTopRight.x;
                Integer bottomRightY = PART2 ? potentialTopRight.y + xDistance : potentialTopRight.y + xDistance;

                // Are there trees at the expected corners?
                boolean treeSquareExists = 
                    trees.stream()
                        .anyMatch(other -> other.x  == bottomLeftX
                            && other.y == bottomLeftY)
                    &&
                    trees.stream()
                        .anyMatch(other -> other.x  == bottomRightX
                            && other.y == bottomRightY);
                if (treeSquareExists) {
                    treeSquareCount++;
                }
                System.out.println();
            }
            System.out.println();
        }
        System.out.println("*** Total tree squares found: " + treeSquareCount + " ***");

        Integer finalTreeSquareCount = treeSquareCount;
        SwingUtilities.invokeLater(
                () -> Day3Visualisation.show(
                        map, trees, PART2, finalTreeSquareCount));
    }

    private static String[][] getMap() {
        InputFile inputFile = new InputFile(DAY);
        
        return TEST_MODE ? InputFile.getStringMap(inputFile.testLines) : InputFile.getStringMap(inputFile.inputLines);
    }

    static class Tree {
        int x;
        int y;

        Tree(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}
