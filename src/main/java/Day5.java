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

public class Day5 {
    static final Boolean TEST_MODE = false;

    public static void main(String[] args) {
        String[] buttons = getButtons();
        System.out.println("Number of buttons: " + buttons.length);

        Set<String> uniqueCombinations = new HashSet<>();

        // get each unique combination of presses (up to 3)
        Queue<String> queue = new ArrayDeque<>(Arrays.asList(buttons));

        while(!queue.isEmpty()) {
            String nextCombo = queue.poll();

            int buttonCount = nextCombo.replaceAll("[^ ]", "").length() + 1; // number of buttons = spaces + 1
            
            for (String button : buttons) {
                if (buttonCount < 3) {
                    String newCombo = nextCombo + " " + button;
                    uniqueCombinations.add(newCombo);
                    queue.offer(newCombo);
                }    
            }
        }

        System.out.println("Unique combinations:" + uniqueCombinations.size());

        Set<String> uniqueAnswers = new HashSet<String>();

        for (String combo : uniqueCombinations) {
            String output = getButtonOutput(combo);
            uniqueAnswers.add(output);
            System.out.println();

        }

        System.out.println("Number of unique answers: " + uniqueAnswers.size());

        List<String> sortedAnswers = new ArrayList<>(uniqueAnswers);
        Collections.sort(sortedAnswers); 

        Integer partOneAnswer = 0;

        for(String answer : sortedAnswers) {
            System.out.println("Answer = " + answer);
            partOneAnswer += Integer.parseInt(answer);
        }

        System.out.println("Part 1 answer: " + partOneAnswer);
        
    }

    private static String getButtonOutput(String combination) {
        String[] buttons = combination.split(" ");
        String output = "0";
        for (String button : buttons) {
            System.out.println("press button " + button + " on current number: " + output);

            if(button.equals("[oct]")) {
                System.out.println("button returns octal of " + output);
                if(!output.equals("0")){
                    output = Integer.toOctalString(Integer.parseInt(output));
                }
            } else if(button.equals("[bksp]")) {
                System.out.println("button deletes last digit of " + output);
                if(output.length() == 1){
                    output = "0";
                } else {
                    output = output.substring(0, output.length()-1);
                }
                System.out.println("after bskp: " + output);
            } else if(button.matches("\\[\\d+\\]")) {
                System.out.println("button is number");
                if(output.equals("0")){
                    output = button.replaceAll("[\\[\\]]", "");
                } else {
                    output += button.replaceAll("[\\[\\]]", "");
                }
            } else if(button.matches("\\[\\*\\d+\\]")) {
                System.out.println("button multiplies by a number");
                output = String.valueOf(
                    Integer.parseInt(output) * Integer.parseInt(button.replaceAll("[\\[*\\]]", ""))
                );
            } else if(button.matches("\\[\\/\\d+\\]")) {
                System.out.println("button divides by a number");
                output = String.valueOf(
                    Integer.parseInt(output) / Integer.parseInt(button.replaceAll("[\\[/\\]]", ""))
                );
            } else if(button.matches("\\[\\d+\\->\\d+\\]")) {
                if(output.equals("0")){
                    output = button.substring(button.indexOf(">")+1, button.indexOf(">")+2);
                } else {
                    String A = button.substring(button.indexOf("-")-1, button.indexOf("-"));
                    String B = button.substring(button.indexOf(">")+1, button.indexOf(">")+2);
                    System.out.println("button replaces " + A + " number by " + B);
                    output = output.replaceAll(A, B);
                }
            } else {
                System.out.println("ERROR -- button function not recognised");
            }
        }
        return output;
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
