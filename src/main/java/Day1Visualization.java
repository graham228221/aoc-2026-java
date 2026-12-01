// AI generated visual

package main.java;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

final class Day1Visualization {
    private Day1Visualization() {
    }

    static void show(List<Map.Entry<String, List<String>>> sortedGroups) {
        JFrame frame = new JFrame("Advent of Code - Day 1");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(new Day1Panel(sortedGroups));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static final class Day1Panel extends JPanel {
        private static final int WIDTH = 1100;
        private static final int HEIGHT = 720;
        private static final Color BACKGROUND = new Color(13, 17, 23);

        private final List<Map.Entry<String, List<String>>> sortedGroups;

        private Day1Panel(List<Map.Entry<String, List<String>>> sortedGroups) {
            this.sortedGroups = List.copyOf(sortedGroups);
            setPreferredSize(new Dimension(WIDTH, HEIGHT));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            BufferedImage frame = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
            Graphics2D imageGraphics = frame.createGraphics();
            imageGraphics.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            imageGraphics.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            paintVisualization(imageGraphics);
            imageGraphics.dispose();

            Graphics2D output = (Graphics2D) graphics.create();
            output.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            output.drawImage(frame, 0, 0, getWidth(), getHeight(), null);
            output.dispose();
        }

        private void paintVisualization(Graphics2D graphics) {
            graphics.setColor(BACKGROUND);
            graphics.fillRect(0, 0, WIDTH, HEIGHT);
            drawChart(graphics);
        }

        private void drawChart(Graphics2D graphics) {
            int chartX = 48;
            int chartY = 40;
            int chartWidth = WIDTH - 2 * chartX;
            int chartHeight = HEIGHT - 80;
            double slotWidth = (double) chartWidth / Math.max(1, sortedGroups.size());
            int maxCount = sortedGroups.stream()
                    .mapToInt(entry -> entry.getValue().size())
                    .max()
                    .orElse(1);

            graphics.setColor(new Color(67, 79, 95));
            graphics.setStroke(new BasicStroke(1.2f));
            graphics.drawLine(
                    chartX,
                    chartY + chartHeight,
                    chartX + chartWidth,
                    chartY + chartHeight);

            for (int index = 0; index < sortedGroups.size(); index++) {
                int count = sortedGroups.get(index).getValue().size();
                int height = Math.max(
                        3,
                        (int) Math.round(
                                (double) count / maxCount * (chartHeight - 25)));
                int x = chartX + (int) Math.round(index * slotWidth);
                int nextX = chartX
                        + (int) Math.round((index + 1) * slotWidth);
                int barWidth = Math.max(1, nextX - x);
                int visibleBarWidth = Math.max(
                        1, barWidth - (slotWidth > 3 ? 1 : 0));
                int y = chartY + chartHeight - height;
                boolean part1Value = index < 3;
                boolean part2Value = index >= sortedGroups.size() - 3;

                if (part1Value) {
                    graphics.setPaint(new GradientPaint(
                            x,
                            y,
                            new Color(255, 216, 118),
                            x,
                            y + height,
                            new Color(229, 153, 42)));
                } else if (part2Value) {
                    graphics.setPaint(new GradientPaint(
                            x,
                            y,
                            new Color(115, 235, 243),
                            x,
                            y + height,
                            new Color(45, 155, 190)));
                } else {
                    graphics.setColor(new Color(91, 105, 125));
                }
                graphics.fillRoundRect(x, y, visibleBarWidth, height, 5, 5);
            }
        }
    }
}
