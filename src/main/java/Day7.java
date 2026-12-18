package main.java;

// import java.util.Arrays;
import java.util.List;
import main.java.utils.InputFile;

public class Day7 {
    static final Boolean TEST_MODE = false;
    static final Integer DAY = 7;

    static List<Waypoint> waypoints = new java.util.ArrayList<>();

    public static void main(String[] args) {
        List<String> instructions = TEST_MODE ? new InputFile(DAY).testLines : new InputFile(DAY).inputLines;

        System.out.println("number of instructions: " + instructions.size()+ "\n");

        for (String instruction : instructions) {
            System.out.println("Instruction: " + instruction);

            String[] parts = instruction.split(" ", 2);
            String name = parts[0];
            String description = parts[1];
            waypoints.add(new Waypoint(name, description));
            System.out.println();
        }

        System.out.println("Waypoints created:" + waypoints.size());
        System.out.println("\n-----\n");

        Waypoint shovel = findWaypointByName("SHOVEL");
        if(shovel != null) {
            System.out.println("Found shovel waypoint: " + shovel.name);
            System.out.println("Shovel description: " + shovel.description);
        } else {
            System.out.println("Shovel waypoint not found");
        }
        findWaypointLocation(shovel);

        System.out.println(shovel.name + " is at coordinates: " + shovel.x + "," + shovel.y + " (Part 1 answer)");

        // Min and max coordinates among all waypoints
        int minX = 0;
        int minY = 0;
        int maxX = 0;
        int maxY = 0;
        for(Waypoint waypoint : waypoints) {
                
                if(waypoint.x == 0){
                    System.out.println("Finding location for waypoint: " + waypoint.name);
                    findWaypointLocation(waypoint);
                }
            
                if(waypoint.x > maxX) maxX = waypoint.x;
                if(waypoint.y > maxY) maxY = waypoint.y;
                if(minX == 0 || waypoint.x < minX) minX = waypoint.x;
                if(minY == 0 || waypoint.y < minY) minY = waypoint.y;
        }

        Waypoint waypointX = findWaypointByName("X");
        Waypoint waypointGG = findWaypointByName("GG");
        Waypoint waypointDFVGMW = findWaypointByName("DFVGMW");
        Waypoint waypointPPSS = findWaypointByName("PPSS");

        if(waypointX == null){
            System.out.println("Waypoint X not found");
        } else {
            System.out.println("Coordinates for X: " + waypointX.x + ", " + waypointX.y);
        }

        if(waypointGG == null){
            System.out.println("Waypoint GG not found");
        } else {
            System.out.println("Coordinates for GG: " + waypointGG.x + ", " + waypointGG.y);
        }

        if(waypointDFVGMW == null){
            System.out.println("Waypoint DFVGMW not found");
        } else {
            System.out.println("Coordinates for DFVGMW: " + waypointDFVGMW.x + ", " + waypointDFVGMW.y);
        }

        if(waypointPPSS == null){
            System.out.println("Waypoint PPSS not found");
        } else {
            System.out.println("Coordinates for PPSS: " + waypointPPSS.x + ", " + waypointPPSS.y);
        }


        // System.out.println("Max coordinates: x=" + maxX + ", y=" + maxY);
        // System.out.println("Min coordinates: x=" + minX + ", y=" + minY);

        // String[][] map = new String[maxY + 1 - minY][maxX + 1 - minX];

        // for(int i = minY; i <= maxY; i++) {
        //     for(int j = minX; j <= maxX; j++) {
        //         map[i - minY][j - minX] = waypointExistsAtCoordinates(j, i) ? "#," : "*,";
        //     }
        // }

        // System.out.println("--- Map ---");

        // //print map:
        // String strMap = "";
        // for (String[] row : map) {
        //     strMap += String.join("", Arrays.asList(row)) + "\n";
        // }

        // System.out.println(strMap);

        // System.out.println("--- End Map ---");
    }

    static class Waypoint {
        
        String name;
        String description;
        
        // known coordinates
        int x;
        int y;

        // relative to another waypoint
        int dx;
        int dy;
        String relativeTo;

        // between two waypoints
        String betweenA;
        String betweenB;

        Waypoint(String name, String description) {
            System.out.println("Creating waypoint: " + name + " with description: " + description);
            this.name = name;
            this.description = description;
            if(description.contains("is at")) {
                // A is at 10606,13707
                String[] coords = description.replace("is at ", "").split(",");
                this.x = Integer.parseInt(coords[0]);
                this.y = Integer.parseInt(coords[1]);
                System.out.println("Parsed coordinates: x=" + this.x + ", y=" + this.y);
            } else if(description.contains("from")) {
                // B is +17,-161 from A
                String[] parts = description.replace(" is ", "").replace(" from ", " ").split(" ");
                this.dx = Integer.parseInt(parts[1].split(",")[0]);
                this.dy = Integer.parseInt(parts[1].split(",")[1]);
                this.relativeTo = parts[2];
                System.out.println("Parsed relative coordinates: dx=" + this.dx + ", dy=" + this.dy + ", relativeTo=" + this.relativeTo);
            } else if(description.contains("between")) {
                // D is between E and B
                String[] parts = description.replace(" is ", "").replace(" between ", " ").split(" ");
                this.betweenA = parts[1];
                this.betweenB = parts[3];
                System.out.println("Parsed between coordinates: between = " + this.betweenA + " and " + this.betweenB);
            } else {
                System.out.println("Unknown description format: " + description);
            }

        }

    }

    static void findWaypointLocation(Waypoint waypoint) {
        if(waypoint == null) {
            System.out.println("Waypoint not found");
        } else if(waypoint.x != 0 && waypoint.y != 0) {
            System.out.println("Waypoint " + waypoint.name + " has known coordinates: x=" + waypoint.x + ", y=" + waypoint.y);
        } else if(waypoint.relativeTo != null) {
            System.out.println("Waypoint " + waypoint.name + " has relative coordinates: dx=" + waypoint.dx + ", dy=" + waypoint.dy + ", relativeTo=" + waypoint.relativeTo);
            Waypoint relativeWaypoint = findWaypointByName(waypoint.relativeTo);
            if(relativeWaypoint == null){
                System.out.println("Relative waypoint not found: " + waypoint.relativeTo);
                return;
            } else {
                findWaypointLocation(relativeWaypoint);
                waypoint.x = relativeWaypoint.x + waypoint.dx;
                waypoint.y = relativeWaypoint.y + waypoint.dy;
                System.out.println("Calculated coordinates for " + waypoint.name + ": x=" + waypoint.x + ", y=" + waypoint.y);
            }

        } else if(waypoint.betweenA != null && waypoint.betweenB != null) {
            System.out.println("Waypoint " + waypoint.name + " is between " + waypoint.betweenA + " and " + waypoint.betweenB);
            Waypoint betweenAWaypoint = findWaypointByName(waypoint.betweenA);
            Waypoint betweenBWaypoint = findWaypointByName(waypoint.betweenB);

            if(betweenAWaypoint == null || betweenBWaypoint == null) {
                System.out.println("One or both of the waypoints for 'between' not found: " + waypoint.betweenA + ", " + waypoint.betweenB);
                return;
            } else {
                findWaypointLocation(betweenAWaypoint);
                findWaypointLocation(betweenBWaypoint);
                waypoint.x = (betweenAWaypoint.x + betweenBWaypoint.x) / 2;
                waypoint.y = (betweenAWaypoint.y + betweenBWaypoint.y) / 2;
                System.out.println("Calculated coordinates for " + waypoint.name + ": x=" + waypoint.x + ", y=" + waypoint.y);
            }
        }
    }

    static Waypoint findWaypointByName(String name) {
        return waypoints.stream().filter(w -> w.name.equals(name)).findFirst().orElse(null);
    }

    static Boolean waypointExistsAtCoordinates(int x, int y) {
        return waypoints.stream().anyMatch(w -> w.x == x && w.y == y);
    }
}
