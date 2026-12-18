package main.java;

import java.util.ArrayList;

public class Day8 {
    static final Boolean TEST_MODE = true;

    static final String SEED = TEST_MODE ? "abcde" : "mvgwqphb";
    static final Integer START = TEST_MODE ? 60 : 1350;
    static final Integer LENGTH = TEST_MODE ? 8 : 16;
    static final Integer MIN_SEED = START + LENGTH;

    public static void main(String[] args) {
        
        System.out.println("Seed: " + SEED);
        System.out.println("Start: " + START);
        System.out.println("Length: " + LENGTH);
        System.out.println("Min seed: " + MIN_SEED);
        System.out.println();

        ArrayList<String> seedArray = new ArrayList<String>();
        for (char c : SEED.toCharArray()) {
            seedArray.add(String.valueOf(c));
        }
        System.out.println("Seed array: " + seedArray.size());

        Integer step = 0;

        while (seedArray.size() < MIN_SEED) {
            for(int i = step; i >= 0; i--) {
                seedArray.add(seedArray.get(step + i));
            }
            System.out.println("After step " + step + " Seed array: " + seedArray + "\n");
            step++;
        }

        System.out.println("Final seed array: " + seedArray.size());
        System.out.println("Final seed array contents: " + seedArray);

        String password = "";

        for (int i = 0; i < LENGTH; i++) {
            password += seedArray.get(START - 1 + i);
        }

        System.out.println("Password: " + password);
    }
}
