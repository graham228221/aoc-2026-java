package main.java;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.SwingUtilities;

import main.java.utils.InputFile;

public class Day1 {

    static final Boolean TEST_MODE = false;
    static final Integer DAY = 1;
    public static void main(String[] args) {
        List<String> boxes = TEST_MODE ? new InputFile(DAY).testLines : new InputFile(DAY).inputLines;

        System.out.println("number of boxes" + boxes.size());

        Map<String, List<String>> grouped =
                boxes.stream().collect(Collectors.groupingBy(line -> line));

        Integer numberOfTypes = grouped.size();

        System.out.println("Unique types: " + numberOfTypes);

        List<Map.Entry<String, List<String>>> sortedGroups =
        grouped.entrySet().stream()
                .sorted((a, b) -> Integer.compare(
                        b.getValue().size(), a.getValue().size()))
                .collect(Collectors.toList());

        Long part1Answer = Long.parseLong(sortedGroups.get(0).getKey()) 
            * Long.parseLong(sortedGroups.get(1).getKey()) 
            * Long.parseLong(sortedGroups.get(2).getKey());
        
        Long part2Answer = Long.parseLong(sortedGroups.get(numberOfTypes - 1).getKey()) 
            * Long.parseLong(sortedGroups.get(numberOfTypes - 2).getKey()) 
            * Long.parseLong(sortedGroups.get(numberOfTypes - 3).getKey());
        
        System.out.println("Part 1 answer: " + part1Answer);
        System.out.println("Part 2 answer: " + part2Answer);

        // AI Generated:
        SwingUtilities.invokeLater(() -> Day1Visualization.show(sortedGroups));
    }
}
