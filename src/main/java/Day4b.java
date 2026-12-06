package main.java;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Scanner;


public class Day4b {

    static final Boolean TEST_MODE = false;
    static final Integer DAY = 4;
    static final String UNKNOWN = "?";

    
    public static void main(String[] args) {
    
        // Read barcode from input file
        String barcode = readBarcodeFromFile();
        System.out.println(barcode);

        for (int i = 1; i < barcode.length(); i++) {
            System.out.println("\nCould length " + i + " work?");

            HashMap<Integer, String> buckets = new HashMap<Integer, String>();

            Boolean isValid = true;

            for(int j = 0; j < barcode.length(); j++) {
                String str = barcode.substring(j, j + 1);
                Integer bucketNumber = j % i;
                if(!buckets.containsKey(bucketNumber)) {
                    buckets.put(bucketNumber, str);
                } else if(buckets.containsKey(bucketNumber)) {
                    String currentValue = buckets.get(bucketNumber);
                    if(str.equals(UNKNOWN)) {
                        // Do nothing if the current string is unknown
                    } else if(currentValue.equals(UNKNOWN)) {
                        buckets.put(bucketNumber, str);
                    } else if(!currentValue.equals(str)) {
                        System.out.println("-- Conflict detected, invalid answer ---");
                        isValid = false;
                        break;
                    }
                }
            }
            if(isValid) {
                System.out.println(" --- " + i + " IS A VALID ANSWER ! --- ");
                break;
            }
        }


    }

    private static String readBarcodeFromFile() {
        File inputFile = TEST_MODE ? new File("lib/resources/Day4_example2.txt") : new File("lib/resources/Day4.txt");
        String barcode = "";
        try (Scanner myReader = new Scanner(inputFile)) {
            while (myReader.hasNextLine()) {
                barcode += myReader.nextLine();
            }
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
        return barcode;
    }
}
