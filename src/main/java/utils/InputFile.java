package main.java.utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

public class InputFile {

    public List<String> inputLines;
    public List<String> testLines;

    public InputFile(Integer dayNumber) {
        inputLines = getLines(dayNumber);
        testLines = getTestLines(dayNumber);
    }

    private static List<String> getTestLines(Integer dayNumber) {
        try (BufferedReader br = new BufferedReader(
                new FileReader("lib/resources/Day" + dayNumber + "_example.txt"))) {
            return br.lines().toList();
        } catch (IOException e) {
            e.printStackTrace();
            throw new IllegalStateException(e);
        }
    }

    private static List<String> getLines(Integer dayNumber) {
        try (BufferedReader br = new BufferedReader(
                new FileReader("lib/resources/Day" + dayNumber + ".txt"))) {
            return br.lines().toList();
        } catch (IOException e) {
            e.printStackTrace();
            throw new IllegalStateException(e);
        }
    }

    public static String[][] getStringMap(List<String> inputLines) {

        if (inputLines.isEmpty()) {
            System.out.println("INPUT IS EMPTY!");
            return null;
        }

        int height = inputLines.size();
        int width = inputLines.get(0).length(); // assumes all rows are the same!

        String[][] map = new String[height][width];

        for (int y = 0; y < inputLines.size(); y++) {

            char[] row = inputLines.get(y).toCharArray();

            for (int x = 0; x < width; x++) {
                map[y][x] = String.valueOf(row[x]);
            }
        }

        return map;
    }

}