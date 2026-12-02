package main.java;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.SwingUtilities;

import main.java.utils.InputFile;

public class Day2 {
    static final Boolean TEST_MODE = false;
    static final Integer DAY = 2;

    static final String WAYPOINT_PATTERN = "roygbv";
    static final Integer WAYPOINT_DISTANCE = WAYPOINT_PATTERN.length();

    public static void main(String[] args) {
        String robotInstructions = TEST_MODE ? new InputFile(DAY).testLines.get(0) : new InputFile(DAY).inputLines.get(0);
        String[] robotSteps = robotInstructions.split("");

        System.out.println("number of steps: " + robotSteps.length);

        int currentPlace = 0;
        var distance = 0;

        for (String step : robotSteps) {
            int stepIndex = WAYPOINT_PATTERN.indexOf(step);
            distance += calculateDistance(stepIndex, currentPlace);
            currentPlace = stepIndex;

        }

        System.out.println("total distance (part 1 answer): " + distance);

        Map<String, List<String>> grouped =
                List.of(robotSteps).stream().collect(Collectors.groupingBy(step -> step));

        Integer maxDistance = 0;
        currentPlace = 0;

        System.out.println("--- PART 2 ---");


        if(grouped.containsKey("r")) {
            System.out.println("processing 'r' steps");
            maxDistance += (grouped.get("r").size()) * 6;
        }

        if(grouped.containsKey("v")) {
            System.out.println("processing 'v' steps");
            maxDistance += ((grouped.get("v").size() - 1) * 6);
            int stepIndex = WAYPOINT_PATTERN.indexOf("v");
            maxDistance += calculateDistance(stepIndex, currentPlace);
            currentPlace = WAYPOINT_PATTERN.indexOf("v");
        }

        if(grouped.containsKey("b")) {
            System.out.println("processing 'b' steps");
            maxDistance += ((grouped.get("b").size() - 1) * 6);
            int stepIndex = WAYPOINT_PATTERN.indexOf("b");
            maxDistance += calculateDistance(stepIndex, currentPlace);
            currentPlace = WAYPOINT_PATTERN.indexOf("b");
        }

        if(grouped.containsKey("g")) {
            System.out.println("processing 'g' steps");
            maxDistance += ((grouped.get("g").size() - 1) * 6);
            int stepIndex = WAYPOINT_PATTERN.indexOf("g");
            maxDistance += calculateDistance(stepIndex, currentPlace);
            currentPlace = WAYPOINT_PATTERN.indexOf("g");
        }

        if(grouped.containsKey("y")) {
            System.out.println("processing 'y' steps");
            maxDistance += ((grouped.get("y").size() - 1) * 6);
            int stepIndex = WAYPOINT_PATTERN.indexOf("y");
            maxDistance += calculateDistance(stepIndex, currentPlace);
            currentPlace = WAYPOINT_PATTERN.indexOf("y");
        }

        if(grouped.containsKey("o")) {
            System.out.println("processing 'o' steps");
            maxDistance += ((grouped.get("o").size() - 1) * 6);
            int stepIndex = WAYPOINT_PATTERN.indexOf("o");
            maxDistance += calculateDistance(stepIndex, currentPlace);
            currentPlace = WAYPOINT_PATTERN.indexOf("o");
        }

        System.out.println("max distance (part 2 answer): " + maxDistance);

        int finalPart1Distance = distance;
        int finalPart2Distance = maxDistance;
        SwingUtilities.invokeLater(
                () -> Day2Visualisation.show(
                        robotSteps, finalPart1Distance, finalPart2Distance));
    }

    private static int calculateDistance(int stepIndex, int currentPlace) {
        if (stepIndex <= currentPlace) {
            return WAYPOINT_DISTANCE - Math.abs(stepIndex - currentPlace);
        }

        return Math.abs(stepIndex - currentPlace);
    }
}
