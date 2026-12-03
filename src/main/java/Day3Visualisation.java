package main.java;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.WindowConstants;

final class Day3Visualisation {
    private Day3Visualisation() {
    }

    static void show(
            String[][] map,
            List<Day3.Tree> trees,
            boolean rotatedSquares,
            int expectedSquareCount) {
        JFrame frame = new JFrame("Advent of Code - Day 3");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(
                new Day3Panel(map, trees, rotatedSquares, expectedSquareCount));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static final class Day3Panel extends JPanel {
        private static final int WIDTH = 1100;
        private static final int HEIGHT = 720;
        private static final int FRAME_DELAY = 16;
        private static final int TARGET_ANIMATION_MS = 25_000;
        private static final int MAX_VISIBLE_SQUARES = 45;
        private static final Color BACKGROUND = new Color(13, 17, 23);
        private static final Color PANEL = new Color(24, 31, 42);
        private static final Color GRID = new Color(54, 65, 81);
        private static final Color TREE_DIM = new Color(67, 194, 117, 110);
        private static final Color CANDIDATE = new Color(255, 190, 70);
        private static final Color SUCCESS = new Color(87, 224, 238);
        private static final Color MISS = new Color(244, 96, 109);
        private static final Color MUTED = new Color(145, 156, 174);

        private final String[][] map;
        private final List<Point> trees;
        private final Set<Point> treeLocations;
        private final boolean rotatedSquares;
        private final int expectedSquareCount;
        private final long totalAttempts;
        private final double candidateProgressPerFrame;
        private final Deque<Square> visibleSquares = new ArrayDeque<>();
        private final Timer timer;

        private int topLeftIndex;
        private int topRightIndex;
        private long attemptsChecked;
        private int squaresFound;
        private double candidateProgress;
        private Square currentSquare;
        private boolean complete;

        private Day3Panel(
                String[][] map,
                List<Day3.Tree> trees,
                boolean rotatedSquares,
                int expectedSquareCount) {
            this.map = copyMap(map);
            this.trees = trees.stream()
                    .map(tree -> new Point(tree.x, tree.y))
                    .toList();
            this.treeLocations = new HashSet<>(this.trees);
            this.rotatedSquares = rotatedSquares;
            this.expectedSquareCount = expectedSquareCount;
            this.totalAttempts = countAttempts();
            this.candidateProgressPerFrame = totalAttempts == 0
                    ? 1.0
                    : Math.max(
                            FRAME_DELAY / 85.0,
                            totalAttempts * FRAME_DELAY / (double) TARGET_ANIMATION_MS);

            setPreferredSize(new Dimension(WIDTH, HEIGHT));
            timer = new Timer(FRAME_DELAY, event -> advanceAnimation());
            timer.start();
            advanceToNextCandidate();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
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
            if (complete || currentSquare == null) {
                return;
            }

            candidateProgress += candidateProgressPerFrame;
            int completedCandidates = (int) candidateProgress;
            candidateProgress -= completedCandidates;
            for (int index = 0;
                    index < completedCandidates && currentSquare != null;
                    index++) {
                finishCurrentCandidate();
            }
            repaint();
        }

        private void finishCurrentCandidate() {
            attemptsChecked++;
            currentSquare = currentSquare.withResult(
                    treeLocations.contains(currentSquare.bottomLeft())
                            && treeLocations.contains(currentSquare.bottomRight()));
            if (currentSquare.exists()) {
                squaresFound++;
                visibleSquares.addLast(currentSquare);
                while (visibleSquares.size() > MAX_VISIBLE_SQUARES) {
                    visibleSquares.removeFirst();
                }
            }
            advanceToNextCandidate();
        }

        private void advanceToNextCandidate() {
            while (topLeftIndex < trees.size()) {
                Point topLeft = trees.get(topLeftIndex);
                while (topRightIndex < trees.size()) {
                    Point topRight = trees.get(topRightIndex++);
                    if (!isCandidate(topLeft, topRight)) {
                        continue;
                    }

                    int xDistance = topRight.x() - topLeft.x();
                    int yDistance = rotatedSquares
                            ? topRight.y() - topLeft.y()
                            : 0;
                    Point bottomLeft = new Point(
                            topLeft.x() - yDistance,
                            topLeft.y() + xDistance);
                    Point bottomRight = new Point(
                            topRight.x() - yDistance,
                            topRight.y() + xDistance);
                    currentSquare = new Square(
                            topLeft, topRight, bottomRight, bottomLeft, false);
                    return;
                }
                topLeftIndex++;
                topRightIndex = 0;
            }

            currentSquare = null;
            complete = true;
        }

        private boolean isCandidate(Point topLeft, Point topRight) {
            if (rotatedSquares) {
                return topRight.y() >= topLeft.y()
                        && topRight.x() > topLeft.x();
            }
            return topRight.y() == topLeft.y()
                    && topRight.x() > topLeft.x();
        }

        private long countAttempts() {
            long count = 0;
            for (Point topLeft : trees) {
                for (Point topRight : trees) {
                    if (isCandidate(topLeft, topRight)) {
                        count++;
                    }
                }
            }
            return count;
        }

        private void paintVisualisation(Graphics2D g) {
            g.setColor(BACKGROUND);
            g.fillRect(0, 0, WIDTH, HEIGHT);
            drawText(g, "SEARCHING THE FOREST FOR SQUARES", 35, 49, 25, Color.WHITE);
            drawText(
                    g,
                    rotatedSquares
                            ? "Part 2: the two starting trees may define a rotated top edge."
                            : "Part 1: each candidate begins with a horizontal tree pair.",
                    35,
                    77,
                    15,
                    MUTED);

            MapGeometry geometry = drawMap(g);
            drawCompletedSquares(g, geometry);
            drawCurrentCandidate(g, geometry);
            drawStatus(g);
        }

        private MapGeometry drawMap(Graphics2D g) {
            int panelX = 30;
            int panelY = 105;
            int panelWidth = 740;
            int panelHeight = 585;
            g.setColor(PANEL);
            g.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 22, 22);

            int rows = map.length;
            int columns = rows == 0 ? 0 : map[0].length;
            double cellSize = Math.min(
                    650.0 / Math.max(1, columns),
                    510.0 / Math.max(1, rows));
            double mapWidth = columns * cellSize;
            double mapHeight = rows * cellSize;
            double x = panelX + (panelWidth - mapWidth) / 2.0;
            double y = panelY + (panelHeight - mapHeight) / 2.0;
            int dotRadius = Math.max(1, (int) Math.round(cellSize * 0.30));

            if (cellSize >= 5) {
                g.setColor(GRID);
                g.setStroke(new BasicStroke(0.6f));
                for (int column = 0; column <= columns; column++) {
                    int lineX = (int) Math.round(x + column * cellSize);
                    g.drawLine(
                            lineX,
                            (int) Math.round(y),
                            lineX,
                            (int) Math.round(y + mapHeight));
                }
                for (int row = 0; row <= rows; row++) {
                    int lineY = (int) Math.round(y + row * cellSize);
                    g.drawLine(
                            (int) Math.round(x),
                            lineY,
                            (int) Math.round(x + mapWidth),
                            lineY);
                }
            }

            g.setColor(TREE_DIM);
            for (Point tree : trees) {
                int centreX = (int) Math.round(
                        x + (tree.x() + 0.5) * cellSize);
                int centreY = (int) Math.round(
                        y + (tree.y() + 0.5) * cellSize);
                g.fillOval(
                        centreX - dotRadius,
                        centreY - dotRadius,
                        dotRadius * 2 + 1,
                        dotRadius * 2 + 1);
            }

            drawText(g, "TREE MAP", panelX + 25, panelY + 28, 14, MUTED);
            drawText(
                    g,
                    columns + " × " + rows,
                    panelX + panelWidth - 80,
                    panelY + 28,
                    13,
                    MUTED);
            return new MapGeometry(x, y, cellSize, panelX, panelY, panelWidth, panelHeight);
        }

        private void drawCompletedSquares(
                Graphics2D g, MapGeometry geometry) {
            g.setClip(
                    geometry.panelX(),
                    geometry.panelY(),
                    geometry.panelWidth(),
                    geometry.panelHeight());
            g.setColor(new Color(SUCCESS.getRed(), SUCCESS.getGreen(), SUCCESS.getBlue(), 45));
            g.setStroke(new BasicStroke(1.2f));
            for (Square square : visibleSquares) {
                drawSquareOutline(g, square, geometry, 1.0);
            }
            g.setClip(null);
        }

        private void drawCurrentCandidate(
                Graphics2D g, MapGeometry geometry) {
            if (currentSquare == null) {
                return;
            }

            g.setClip(
                    geometry.panelX(),
                    geometry.panelY(),
                    geometry.panelWidth(),
                    geometry.panelHeight());
            boolean currentExists =
                    treeLocations.contains(currentSquare.bottomLeft())
                            && treeLocations.contains(currentSquare.bottomRight());
            Color lineColour = currentExists ? SUCCESS : CANDIDATE;
            g.setColor(lineColour);
            g.setStroke(new BasicStroke(
                    2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            drawSquareOutline(
                    g,
                    currentSquare,
                    geometry,
                    Math.min(1.0, candidateProgress * 4.0));

            drawPoint(g, currentSquare.topLeft(), geometry, CANDIDATE, true);
            drawPoint(g, currentSquare.topRight(), geometry, CANDIDATE, true);
            drawPoint(
                    g,
                    currentSquare.bottomLeft(),
                    geometry,
                    currentExists ? SUCCESS : MISS,
                    treeLocations.contains(currentSquare.bottomLeft()));
            drawPoint(
                    g,
                    currentSquare.bottomRight(),
                    geometry,
                    currentExists ? SUCCESS : MISS,
                    treeLocations.contains(currentSquare.bottomRight()));
            g.setClip(null);
        }

        private void drawSquareOutline(
                Graphics2D g,
                Square square,
                MapGeometry geometry,
                double progress) {
            Point2D[] corners = {
                    geometry.centre(square.topLeft()),
                    geometry.centre(square.topRight()),
                    geometry.centre(square.bottomRight()),
                    geometry.centre(square.bottomLeft()),
                    geometry.centre(square.topLeft())
            };
            double remaining = progress * 4.0;
            for (int index = 0; index < 4 && remaining > 0; index++) {
                double edgeProgress = Math.min(1.0, remaining);
                Point2D start = corners[index];
                Point2D end = corners[index + 1];
                double x = start.getX()
                        + (end.getX() - start.getX()) * edgeProgress;
                double y = start.getY()
                        + (end.getY() - start.getY()) * edgeProgress;
                g.draw(new Line2D.Double(start.getX(), start.getY(), x, y));
                remaining -= edgeProgress;
            }
        }

        private void drawPoint(
                Graphics2D g,
                Point point,
                MapGeometry geometry,
                Color colour,
                boolean filled) {
            Point2D centre = geometry.centre(point);
            int radius = Math.max(4, (int) Math.round(geometry.cellSize() * 0.8));
            g.setColor(colour);
            if (filled) {
                g.fillOval(
                        (int) centre.getX() - radius,
                        (int) centre.getY() - radius,
                        radius * 2,
                        radius * 2);
            } else {
                g.setStroke(new BasicStroke(2f));
                g.drawOval(
                        (int) centre.getX() - radius,
                        (int) centre.getY() - radius,
                        radius * 2,
                        radius * 2);
            }
        }

        private void drawStatus(Graphics2D g) {
            int x = 800;
            int y = 105;
            int width = 270;
            int height = 585;
            g.setColor(PANEL);
            g.fillRoundRect(x, y, width, height, 22, 22);

            drawText(g, complete ? "SEARCH COMPLETE" : "CURRENT CANDIDATE", x + 24, 150,
                    15, complete ? SUCCESS : Color.WHITE);
            drawText(g, formatCount(attemptsChecked) + " / " + formatCount(totalAttempts),
                    x + 24, 202, 23, Color.WHITE);
            drawText(g, "candidate pairs checked", x + 24, 225, 13, MUTED);

            g.setColor(GRID);
            g.drawLine(x + 24, 250, x + width - 24, 250);
            drawText(g, "SQUARES FOUND", x + 24, 282, 13, MUTED);
            drawText(g, String.valueOf(squaresFound), x + 24, 330, 43, SUCCESS);
            if (complete) {
                Color resultColour =
                        squaresFound == expectedSquareCount ? SUCCESS : MISS;
                drawText(
                        g,
                        "solver result: " + expectedSquareCount,
                        x + 24,
                        357,
                        14,
                        resultColour);
            }

            g.setColor(GRID);
            g.drawLine(x + 24, 385, x + width - 24, 385);
            drawText(g, "HOW A CHECK WORKS", x + 24, 420, 13, MUTED);
            drawLegend(g, x + 24, 451, CANDIDATE, "Choose two top trees");
            drawLegend(g, x + 24, 482, SUCCESS, "Both lower corners are trees");
            drawLegend(g, x + 24, 513, MISS, "A lower corner is missing");

            if (currentSquare != null) {
                drawText(
                        g,
                        "TOP (" + currentSquare.topLeft().x()
                                + ", " + currentSquare.topLeft().y() + ")",
                        x + 24,
                        564,
                        13,
                        Color.WHITE);
                drawText(
                        g,
                        "→   (" + currentSquare.topRight().x()
                                + ", " + currentSquare.topRight().y() + ")",
                        x + 24,
                        588,
                        13,
                        Color.WHITE);
            }
            drawText(
                    g,
                    "Amber points = starting pair",
                    x + 24,
                    646,
                    12,
                    MUTED);
        }

        private static void drawLegend(
                Graphics2D g, int x, int y, Color colour, String label) {
            g.setColor(colour);
            g.fillOval(x, y - 10, 10, 10);
            drawText(g, label, x + 20, y, 13, MUTED);
        }

        private static String formatCount(long value) {
            if (value < 1_000) {
                return Long.toString(value);
            }
            if (value < 1_000_000) {
                return String.format("%.1fk", value / 1_000.0);
            }
            return String.format("%.1fm", value / 1_000_000.0);
        }

        private static void drawText(
                Graphics2D g,
                String text,
                int x,
                int y,
                int size,
                Color colour) {
            g.setColor(colour);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, size));
            g.drawString(text, x, y);
        }

        private static String[][] copyMap(String[][] map) {
            String[][] copy = new String[map.length][];
            for (int row = 0; row < map.length; row++) {
                copy[row] = map[row].clone();
            }
            return copy;
        }
    }

    private record Point(int x, int y) {
    }

    private record Square(
            Point topLeft,
            Point topRight,
            Point bottomRight,
            Point bottomLeft,
            boolean exists) {
        private Square withResult(boolean result) {
            return new Square(
                    topLeft, topRight, bottomRight, bottomLeft, result);
        }
    }

    private record MapGeometry(
            double x,
            double y,
            double cellSize,
            int panelX,
            int panelY,
            int panelWidth,
            int panelHeight) {
        private Point2D centre(Point point) {
            return new Point2D.Double(
                    x + (point.x() + 0.5) * cellSize,
                    y + (point.y() + 0.5) * cellSize);
        }
    }
}
