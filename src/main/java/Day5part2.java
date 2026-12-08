package main.java;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;
import java.util.Set;

public class Day5part2 {
    static final Boolean TEST_MODE = false;

    public static void main(String[] args) {
        String[] buttons = getButtons();
        System.out.println("--- Number of buttons: " + buttons.length + "---\n");

        Set<Integer> uniqueOutputs = new HashSet<>(Arrays.asList(0));

        Queue<Integer> queue = new ArrayDeque<>(Arrays.asList(0));


        while(!queue.isEmpty()) {
            Integer nextNumber = queue.poll();

                    for(String button : buttons){
                        Integer output = Integer.parseInt(getButtonOutput(String.valueOf(nextNumber), button));
                        System.out.println("Output from " + nextNumber + " using button " + button + " is: " + output);
                        if(uniqueOutputs.contains(output)) {
                            //System.out.println("Already seen this output: " + output + "\n");
                        } else if(output >= 10000) {
                            //System.out.println("Output is over 100 - stick\n");
                        }
                        else {
                            uniqueOutputs.add(output);
                            queue.offer(output);
                        }
                    }
                  
            }


        Long partTwoAnswer = 0L;

        List<Integer> sortedAnswers = new ArrayList<>(uniqueOutputs);
        Collections.sort(sortedAnswers); 

        for(Integer output : sortedAnswers) {
            System.out.println("Possible answer: " + output);
            partTwoAnswer += output;
        }

        System.out.println("Part 2 answer: " + partTwoAnswer);
        
    }

    private static String getButtonOutput(String input, String button) {

        if(button.equals("[oct]")) {
            return Integer.toOctalString(Integer.parseInt(input));
        } else if(button.equals("[bksp]")) {
            if(input.length() == 1){
                return "0";
            } else {
                return input.substring(0, input.length()-1);
            }

        } else if(button.matches("\\[\\d+\\]")) {
            if(input.equals("0")){
                return button.replaceAll("[\\[\\]]", "");
            } else {
                return input + button.replaceAll("[\\[\\]]", "");
            }

        } else if(button.matches("\\[\\*\\d+\\]")) {
            return String.valueOf(
                Integer.parseInt(input) * Integer.parseInt(button.replaceAll("[\\[*\\]]", ""))
            );

        } else if(button.matches("\\[\\/\\d+\\]")) {
            return String.valueOf(
                Integer.parseInt(input) / Integer.parseInt(button.replaceAll("[\\[/\\]]", ""))
            );

        } else if(button.matches("\\[\\d+\\->\\d+\\]")) {
            if(input.equals("0")){
                return button.substring(button.indexOf(">")+1, button.indexOf(">")+2);
            } else {
                String A = button.substring(button.indexOf("-")-1, button.indexOf("-"));
                String B = button.substring(button.indexOf(">")+1, button.indexOf(">")+2);
                return input.replaceAll(A, B);
            }
        } else {
            System.out.println("ERROR -- button function not recognised");
        }
        return "ERROR";
    }

    private static String[] getButtons() {
        File inputFile = TEST_MODE ? new File("lib/resources/Day5_example.txt") : new File("lib/resources/Day5.txt");
        String inputString = "";
        try (Scanner myReader = new Scanner(inputFile)) {
            while (myReader.hasNextLine()) {
                inputString += myReader.nextLine();
            }
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }

        System.out.println(inputString);

        return inputString.split(" ");
    }
}
