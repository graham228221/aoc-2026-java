package main.java;

import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayDeque;
import java.util.Arrays;

import main.java.utils.InputFile;

public class Day4 {
    static final Boolean TEST_MODE = true;
    static final Integer DAY = 4;
    static final String UNKNOWN = "?";

    public static void main(String[] args) {
        List<String> barcodes = TEST_MODE ? new InputFile(DAY).testLines : new InputFile(DAY).inputLines;

        System.out.println("\nnumber of barcodes: " + barcodes.size() + "\n");

        Integer partOneAnswer = 0;

        for (String barcode : barcodes) {
            partOneAnswer += returnMinimumInstruction(barcode);
            System.out.println();
        }

        System.out.println("Part One Answer: " + partOneAnswer);
    }

    private static Integer returnMinimumInstruction(String barcode) {
        System.out.println("\nProcessing barcode: " + barcode);
        String[] barcodeArray = barcode.split("");
        Set<String> uniqueLetters = new HashSet<>(Arrays.asList(barcodeArray));
        uniqueLetters.remove(UNKNOWN);

        if(uniqueLetters.size() <= 1) {
            System.out.println("Single letter barcode can be completed with single instruction");
            return 1;
        } else if(uniqueLetters.size() == barcodeArray.length) {
            System.out.println("All letters are unique, each requires a separate instruction");
            return uniqueLetters.size();
        } else {
            Integer minimumInstructions = 0;

            // need to keep testing combinations of letters to find minimum instructions
            Queue<String> queue = new ArrayDeque<>(uniqueLetters);

            while(!queue.isEmpty()) {
                String testInstruction = queue.poll();
                if (isInstructionValid(testInstruction, barcodeArray)) {
                    System.out.println("Valid instruction found: " + testInstruction);
                    return testInstruction.length();
                }
                if (testInstruction.length() < barcodeArray.length) {
                    for (String letter : uniqueLetters) {
                        queue.offer(testInstruction + letter);
                    }
                } else {
                    System.out.println("-- Something went wrong! Instruction can't be longer than original barcode --");
                }
            }

            
            return minimumInstructions;
        }
    }

    private static Boolean isInstructionValid(String instruction, String[] barcodeArray) {
        
        String[] instructionArray = instruction.split("");
        
        for (int i = 0; i < barcodeArray.length; i++) {
            String barcodeLetter = barcodeArray[i];
            String instructionLetter = instructionArray[i % instructionArray.length];
            if(!barcodeLetter.equals(UNKNOWN) && !barcodeLetter.equals(instructionLetter)) {
                return false;
            }
        }

        return true;
    }
}
