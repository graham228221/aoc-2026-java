package main.java;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.WindowConstants;

final class Day2Visualisation {
    private Day2Visualisation() {
    }

    static void show(String[] steps, int part1Distance, int part2Distance) {
        JFrame frame = new JFrame("Advent of Code - Day 2");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(new Day2Panel(steps, part1Distance, part2Distance));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static final class Day2Panel extends JPanel {
        private static final int WIDTH = 1100;
        private static final int HEIGHT = 720;
        private static final int FRAME_DELAY = 16;
        private static final double STEP_DURATION = 55.0;
        private static final String WAYPOINTS = "roygbv";
        private static final String PART_2_ORDER = "rvbg yo".replace(" ", "");
        private static final Color BACKGROUND = new Color(13, 17, 23);
        private static final Color PANEL = new Color(24, 31, 42);
        private static final Color MUTED = new Color(145, 156, 174);
        private static final Map<Character, Color> COLOURS = Map.of(
                'r', new Color(244, 76, 92),
                'o', new Color(255, 153, 51),
                'y', new Color(246, 215, 73),
                'g', new Color(67, 194, 117),
                'b', new Color(65, 158, 247),
                'v', new Color(157, 99, 238));

        private final String[] steps;
        private final int part1Distance;
        private final int part2Distance;
        private final Map<Character, Integer> counts = new HashMap<>();
        private final Timer timer;
        private int currentStep;
        private double stepProgress;

        private Day2Panel(String[] steps, int part1Distance, int part2Distance) {
            this.steps = steps.clone();
            this.part1Distance = part1Distance;
            this.part2Distance = part2Distance;
            for (String step : steps) {
                char waypoint = step.charAt(0);
                counts.merge(waypoint, 1, Integer::sum);
            }
            setPreferredSize(new Dimension(WIDTH, HEIGHT));
            timer = new Timer(FRAME_DELAY, event -> advanceAnimation());
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.scale((double) getWidth() / WIDTH, (double) getHeight() / HEIGHT);
            paintVisualisation(g);
            g.dispose();
        }

        @Override
        public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }

        private void advanceAnimation() {
            if (steps.length == 0) {
                return;
            }

            stepProgress += FRAME_DELAY / STEP_DURATION;
            while (stepProgress >= 1.0) {
                stepProgress -= 1.0;
                currentStep++;
            }
            if (currentStep >= steps.length) {
                currentStep = 0;
                stepProgress = 0;
            }
            repaint();
        }

        private void paintVisualisation(Graphics2D g) {
            g.setColor(BACKGROUND);
            g.fillRect(0, 0, WIDTH, HEIGHT);
            drawText(g, "THE CLOCKWISE COLOUR TRACK", 45, 52, 25, Color.WHITE);
            drawText(g, "Each instruction moves the robot to that waypoint, clockwise only.",
                    45, 80, 15, MUTED);

            drawTrack(g);
            drawPartTwo(g);
            drawTape(g);
        }

        private void drawTrack(Graphics2D g) {
            int centreX = 270;
            int centreY = 335;
            int radius = 150;

            g.setColor(PANEL);
            g.fillRoundRect(35, 110, 470, 430, 22, 22);
            g.setColor(new Color(66, 77, 92));
            g.setStroke(new BasicStroke(18f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawOval(centreX - radius, centreY - radius, radius * 2, radius * 2);

            g.setColor(new Color(105, 119, 139));
            g.setStroke(new BasicStroke(2f));
            g.draw(new Arc2D.Double(
                    centreX - radius - 24, centreY - radius - 24,
                    (radius + 24) * 2.0, (radius + 24) * 2.0,
                    20, -32, Arc2D.OPEN));
            drawArrowHead(g, centreX + radius + 18, centreY - 52, -0.45);

            for (int index = 0; index < WAYPOINTS.length(); index++) {
                double angle = Math.toRadians(-90 + index * 60.0);
                int x = centreX + (int) Math.round(Math.cos(angle) * radius);
                int y = centreY + (int) Math.round(Math.sin(angle) * radius);
                char waypoint = WAYPOINTS.charAt(index);

                g.setColor(COLOURS.get(waypoint));
                g.fillOval(x - 25, y - 25, 50, 50);
                g.setColor(BACKGROUND);
                drawCentredText(g, String.valueOf(waypoint).toUpperCase(), x, y, 20, true);
                g.setColor(Color.WHITE);
            }

            drawRobot(g, centreX, centreY, radius);

            String target = steps.length == 0 ? "-" : steps[currentStep].toUpperCase();
            drawText(g, "STEP " + Math.min(currentStep + 1, steps.length), 75, 482, 15, Color.WHITE);
        }

        private void drawRobot(Graphics2D g, int centreX, int centreY, int radius) {
            if (steps.length == 0) {
                return;
            }

            int fromIndex = currentStep == 0
                    ? 0
                    : WAYPOINTS.indexOf(steps[currentStep - 1]);
            int toIndex = WAYPOINTS.indexOf(steps[currentStep]);
            int distance = (toIndex - fromIndex + WAYPOINTS.length()) % WAYPOINTS.length();
            if (distance == 0) {
                distance = WAYPOINTS.length();
            }

            double startAngle = -90 + fromIndex * 60.0;
            double currentAngle = startAngle + distance * 60.0 * stepProgress;
            Path2D trace = new Path2D.Double();
            for (int sample = 0; sample <= 12; sample++) {
                double angle = Math.toRadians(
                        startAngle + distance * 60.0 * stepProgress * sample / 12.0);
                double x = centreX + Math.cos(angle) * radius;
                double y = centreY + Math.sin(angle) * radius;
                if (sample == 0) {
                    trace.moveTo(x, y);
                } else {
                    trace.lineTo(x, y);
                }
            }

            g.setColor(COLOURS.get(steps[currentStep].charAt(0)));
            g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(trace);

            int robotX = centreX + (int) Math.round(Math.cos(Math.toRadians(currentAngle)) * radius);
            int robotY = centreY + (int) Math.round(Math.sin(Math.toRadians(currentAngle)) * radius);
            g.setColor(new Color(255, 255, 255, 70));
            g.fillOval(robotX - 20, robotY - 20, 40, 40);
            g.setColor(Color.WHITE);
            g.fillOval(robotX - 10, robotY - 10, 20, 20);
            g.setColor(BACKGROUND);
            g.fillOval(robotX - 4, robotY - 4, 8, 8);
        }

        private void drawPartTwo(Graphics2D g) {
            g.setColor(PANEL);
            g.fillRoundRect(535, 110, 530, 430, 22, 22);
            drawText(g, "PART 2: GROUP THE ROBOT'S TRIPS", 565, 150, 17, Color.WHITE);
            drawText(g,
                    "The code moves through waypoint groups in this order,",
                    565, 180, 14, MUTED);
            drawText(g,
                    "looping around the track until each group is exhausted.",
                    565, 200, 14, MUTED);

            int startX = 585;
            int centreY = 318;
            int gap = 72;
            for (int index = 0; index < PART_2_ORDER.length(); index++) {
                char waypoint = PART_2_ORDER.charAt(index);
                int x = startX + index * gap;
                int count = counts.getOrDefault(waypoint, 0);

                g.setColor(COLOURS.get(waypoint));
                g.fillOval(x - 24, centreY - 24, 48, 48);
                g.setColor(BACKGROUND);
                drawCentredText(g, String.valueOf(waypoint).toUpperCase(), x, centreY, 20, true);
                g.setColor(Color.WHITE);
                drawCentredText(g, String.valueOf(count), x, centreY + 44, 14, true);

                if (index < PART_2_ORDER.length() - 1) {
                    g.setColor(MUTED);
                    g.setStroke(new BasicStroke(2f));
                    g.drawLine(x + 27, centreY, x + gap - 28, centreY);
                    drawArrowHead(g, x + gap - 28, centreY, 0);
                }
            }

            drawCentredText(g, "instruction count per group", 800, 390, 12, false);
            g.setColor(new Color(67, 79, 95));
            g.drawLine(565, 425, 1035, 425);
            drawText(g, "MAXIMUM DISTANCE", 565, 472, 13, MUTED);
            drawText(g, String.valueOf(part2Distance), 565, 516, 38, Color.WHITE);
        }

        private void drawTape(Graphics2D g) {
            int x = 35;
            int y = 580;
            int width = 1030;

            drawText(g, "FULL INSTRUCTION SEQUENCE", x, y - 14, 13, MUTED);
            for (int index = 0; index < steps.length; index++) {
                int left = x + (int) Math.round(index * (double) width / steps.length);
                int right = x + (int) Math.round((index + 1) * (double) width / steps.length);
                g.setColor(COLOURS.get(steps[index].charAt(0)));
                g.fillRect(left, y, Math.max(1, right - left), 30);
            }
            g.setColor(new Color(67, 79, 95));
            g.drawRect(x, y, width, 30);
            if (steps.length > 0) {
                int markerX = x
                        + (int) Math.round(
                                (currentStep + 0.5) * width / steps.length);
                g.setColor(Color.WHITE);
                g.fillPolygon(
                        new int[] {markerX - 5, markerX + 5, markerX},
                        new int[] {y - 8, y - 8, y},
                        3);
            }
            drawText(g, "first", x, 635, 12, MUTED);
            drawText(g, steps.length + " steps", x + width / 2 - 27, 635, 12, MUTED);
            drawText(g, "last", x + width - 24, 635, 12, MUTED);
        }

        private static void drawArrowHead(Graphics2D g, int x, int y, double angle) {
            int size = 7;
            double left = angle + Math.PI * 0.82;
            double right = angle - Math.PI * 0.82;
            int[] xPoints = {
                    x,
                    x + (int) Math.round(Math.cos(left) * size),
                    x + (int) Math.round(Math.cos(right) * size)
            };
            int[] yPoints = {
                    y,
                    y + (int) Math.round(Math.sin(left) * size),
                    y + (int) Math.round(Math.sin(right) * size)
            };
            g.fillPolygon(xPoints, yPoints, 3);
        }

        private static void drawText(
                Graphics2D g, String text, int x, int y, int size, Color colour) {
            g.setColor(colour);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, size));
            g.drawString(text, x, y);
        }

        private static void drawCentredText(
                Graphics2D g, String text, int x, int y, int size, boolean bold) {
            g.setFont(new Font(
                    Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(text, x - metrics.stringWidth(text) / 2, y + metrics.getAscent() / 3);
        }
    }
}
