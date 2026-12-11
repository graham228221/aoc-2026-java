package main.java;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import main.java.utils.InputFile;

public class Day6 {
    static final Boolean TEST_MODE = false;
    static final Integer DAY = 6;

    static List<Light> lights = new java.util.ArrayList<>();

    public static void main(String[] args) {
        List<String> instructions = TEST_MODE ? new InputFile(DAY).testLines : new InputFile(DAY).inputLines;

        System.out.println("number of instructions: " + instructions.size()+ "\n");

        // parse initial instructions and create lights
        for (String instruction : instructions) {
            processInstruction(instruction);
        }

        List<Light> initialLights = new ArrayList<>(lights);

        // go back over lights and populate more neighbours
        for (Light light : initialLights) {
            //System.out.println("Light number: " + light.number + ", neighbors: " + light.neighbors);
            for (Integer neighbor : light.neighbors) {
                //System.out.println("  Neighbor: " + neighbor);
                Light neighborLight = lights.stream().filter(l -> l.number == neighbor).findFirst().orElse(null);
                if (neighborLight != null) {
                    //System.out.println("    Neighbor Light found: " + neighborLight.number);
                    if (!neighborLight.neighbors.contains(light.number)) {
                        neighborLight.neighbors.add(light.number);
                    }
                } else {
                    lights.add(new Light(String.valueOf(neighbor), String.valueOf(light.number)));
                }
            }
        }

        lights.forEach(l -> System.out.println("Light number: " + l.number + ", neighbors: " + l.neighbors));
        System.out.print("Number of lights: " + lights.size() + "\n");
        Integer gridSize = (int) Math.sqrt(lights.size());
        System.out.println("Grid size: " + gridSize);

        String[][] map = new String[gridSize][gridSize];

        List<Light> cornerLights = lights.stream().filter(l -> l.neighbors.size() == 2).toList();
        System.out.println("Corner lights: ");
        cornerLights.forEach(l -> System.out.println("  Light number: " + l.number + ", neighbors: " + l.neighbors));
        System.out.println();

        Light firstCorner = cornerLights.get(0); // doesn't matter which one
        map[0][0] = String.valueOf(firstCorner.number);

        // fill the first row based on neighbors of the first corner
        for (int i = 1; i < gridSize; i++) {
            final int col = i;
            //System.out.println("Filling column: " + col);
            Light previous = lights.stream().filter(l -> l.number == Integer.parseInt(map[0][col - 1])).findFirst().orElse(null);
            //System.out.println("Previous light: " + (previous != null ? previous.number : "null"));
            if (previous != null) {
                // each light in row 0 must have no more than 3 neighbours
                List<String> rowContents = java.util.Arrays.asList(map[0]);
                Light next = lights.stream()
                .filter(l -> l.neighbors.contains(previous.number) && l.neighbors.size() < 4 && !rowContents.contains(String.valueOf(l.number)))
                .findFirst()
                .orElse(null);
                if (next != null) {
                    //System.out.println("Next light: " + next.number);
                    next.y = 0;
                    next.x = col;
                    map[0][col] = String.valueOf(next.number);
                }
            }
        }

        System.out.println();

        // fill out next rows:
        for (int i = 1; i < gridSize; i++) {
            final int row = i;
            for(int j = 0; j < gridSize; j++) {
                final int col = j;
                //System.out.println("Filling row: " + i + ", column: " + j);
                Light previous = col > 0 ? lights.stream().filter(l -> l.number == Integer.parseInt(map[row][col - 1])).findFirst().orElse(null) : null;
                //System.out.println("Row: " + row + ", Col: " + col);
                Light above = lights.stream().filter(l -> l.number == Integer.parseInt(map[row - 1][col])).findFirst().orElse(null);
                Light aboveAbove = row > 1 ? lights.stream().filter(l -> l.number == Integer.parseInt(map[row - 2][col])).findFirst().orElse(null) : null;
                //System.out.println("Previous light: " + (previous != null ? previous.number : "null") + ", Above light: " + (above != null ? above.number : "null"));

                Light next = lights.stream()
                .filter(l -> 
                    (previous == null || l.neighbors.contains(previous.number)) 
                    && l.neighbors.contains(above.number) 
                    && (aboveAbove == null || l.number != aboveAbove.number)
                    && !java.util.Arrays.asList(map[row-1]).contains(String.valueOf(l.number))
                )
                .findFirst()
                .orElse(null);
                if (next != null) {
                    //System.out.println("Next light: " + next.number);
                    next.y = row;
                    next.x = col;
                    map[row][col] = String.valueOf(next.number);
                }
            }
        }

        printMap(map);

        System.out.println("Part one answer: " + map[gridSize/2][gridSize/2]);

        // Part 2 translations

        Light one = lights.stream().filter(l -> l.number == 1).findFirst().orElse(null);
        Light two = lights.stream().filter(l -> l.number == 2).findFirst().orElse(null);
        Light three = lights.stream().filter(l -> l.number == 3).findFirst().orElse(null);

        Light targetLight = TEST_MODE ? 
            lights.stream().filter(l -> l.number == 7).findFirst().orElse(null) : 
            lights.stream().filter(l -> l.number == 2026).findFirst().orElse(null);

        Integer oneTargetX = TEST_MODE ? 11 : 47;
        Integer oneTargetY = TEST_MODE ? 20 : 30;

        Integer twoTargetX = TEST_MODE ? 10 : 29;
        Integer twoTargetY = TEST_MODE ? 22 : 59;
        
        Integer threeTargetX = TEST_MODE ? 12 : 56;
        Integer threeTargetY = TEST_MODE ? 20 : 35;

        System.out.println("Light one: " + one.x + ", " + one.y + " | needs to move to " + oneTargetX + ", " + oneTargetY);
        System.out.println("Light two: " + two.x + ", " + two.y + " | needs to move to " + twoTargetX + ", " + twoTargetY);
        System.out.println("Light three: " + three.x + ", " + three.y + " | needs to move to " + threeTargetX + ", " + threeTargetY);

        System.out.println("Target light: " + targetLight.x + ", " + targetLight.y + " | needs to move to ?? , ??");

        // in the example, rotate 180
        // in the real grid, rotate 90 CW and flip horizontally



    }

    private static void processInstruction(String instruction) {
        //System.out.println("Processing instruction: " + instruction);
        lights.add(new Light(instruction.split("-")[0], instruction.split("-")[1]));
    }

    static void printMap(String[][] map) {

        String strMap = "";
        for (String[] row : map) {
            strMap += String.join("-", Arrays.asList(row)) + "\n";
        }

        System.out.println(strMap);
    }

    static class Light {
        
        int number;
        ArrayList<Integer> neighbors;
        
        int x;
        int y;

        Light(String num, String neighbors) {
            this.number = Integer.parseInt(num);
            this.neighbors = new ArrayList<>(List.of(neighbors.split(",")).stream().map(Integer::parseInt).toList());
        }
    }

}
