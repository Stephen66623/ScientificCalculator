package com.codex.calculator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;

/** Custom Java2D components that provide the calculator's sci-fi game appearance. */
final class GameUI {
    private GameUI() {}

    static final Color CYAN = new Color(65, 229, 255);
    static final Color TEXT = new Color(224, 241, 255);
    static final Color MUTED = new Color(123, 151, 181);

    enum ButtonStyle { NUMBER, FUNCTION, OPERATOR, ACTION, EQUALS, DANGER }

    static final class SpaceBackground extends JPanel {
        private static final int STAR_COUNT = 70;
        private final double[] starX = new double[STAR_COUNT];
        private final double[] starY = new double[STAR_COUNT];
        private final double[] starZ = new double[STAR_COUNT];
        private final Random random = new Random(20261202);
        private final Timer animation;
        private float gridOffset;

        SpaceBackground() {
            setLayout(new java.awt.BorderLayout());
            setOpaque(true);
            for (int i = 0; i < STAR_COUNT; i++) resetStar(i, true);
            animation = new Timer(40, event -> {
                for (int i = 0; i < STAR_COUNT; i++) {
                    starZ[i] -= 0.006;
                    if (starZ[i] < 0.08) resetStar(i, false);
                }
                gridOffset = (gridOffset + 0.012f) % 1.0f;
                repaint();
            });
            animation.start();
        }

        void stopAnimation() {
            animation.stop();
        }

        private void resetStar(int index, boolean initial) {
            starX[index] = random.nextDouble() * 2.4 - 1.2;
            starY[index] = random.nextDouble() * 1.5 - 0.75;
            starZ[index] = initial ? 0.08 + random.nextDouble() * 0.92 : 1.0;
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();

            g.setPaint(new GradientPaint(0, 0, new Color(8, 15, 34), 0, height, new Color(2, 5, 14)));
            g.fillRect(0, 0, width, height);
            Point2D center = new Point2D.Float(width * 0.5f, height * 0.18f);
            g.setPaint(new RadialGradientPaint(center, Math.max(width, height) * 0.72f,
                new float[]{0f, 0.45f, 1f},
                new Color[]{new Color(20, 104, 151, 72), new Color(28, 32, 90, 32), new Color(0, 0, 0, 0)}));
            g.fillRect(0, 0, width, height);

            drawStars(g, width, height);
            drawPerspectiveGrid(g, width, height);

            g.setComposite(AlphaComposite.SrcOver.derive(0.055f));
            g.setColor(CYAN);
            for (int y = 0; y < height; y += 5) g.drawLine(0, y, width, y);
            g.dispose();
        }

        private void drawStars(Graphics2D g, int width, int height) {
            for (int i = 0; i < STAR_COUNT; i++) {
                float x = (float) (width * 0.5 + starX[i] / starZ[i] * width * 0.42);
                float y = (float) (height * 0.42 + starY[i] / starZ[i] * height * 0.42);
                if (x < 0 || x > width || y < 0 || y > height) continue;
                float depth = (float) (1.0 - starZ[i]);
                float size = 0.7f + depth * 2.4f;
                int alpha = Math.min(210, 50 + (int) (depth * 180));
                g.setColor(new Color(118, 220, 255, alpha));
                g.fill(new java.awt.geom.Ellipse2D.Float(x, y, size, size));
                if (depth > 0.75f) {
                    g.setStroke(new BasicStroke(Math.max(0.6f, size * 0.35f)));
                    g.drawLine(Math.round(x), Math.round(y), (int) Math.round(x - starX[i] * 5), (int) Math.round(y - starY[i] * 5));
                }
            }
        }

        private void drawPerspectiveGrid(Graphics2D g, int width, int height) {
            int horizon = (int) (height * 0.40);
            g.setStroke(new BasicStroke(1f));
            for (int i = -12; i <= 12; i++) {
                int alpha = 18 + (12 - Math.abs(i)) * 2;
                g.setColor(new Color(35, 181, 226, Math.max(12, alpha)));
                g.drawLine(width / 2, horizon, width / 2 + i * width / 8, height);
            }
            for (int i = 0; i < 20; i++) {
                float t = (i + gridOffset) / 20f;
                int y = horizon + Math.round(t * t * (height - horizon));
                g.setColor(new Color(45, 176, 225, 12 + Math.round(t * 38)));
                g.drawLine(0, y, width, y);
            }
            g.setPaint(new GradientPaint(0, horizon - 3, new Color(60, 221, 255, 0),
                0, horizon + 3, new Color(60, 221, 255, 50)));
            g.fillRect(0, horizon - 3, width, 6);
        }
    }

    static final class DisplayPanel extends JPanel {
        DisplayPanel() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float width = getWidth();
            float height = getHeight();

            g.setColor(new Color(0, 0, 0, 150));
            g.fill(new RoundRectangle2D.Float(5, 11, width - 10, height - 10, 28, 28));
            g.setPaint(new LinearGradientPaint(0, 0, 0, height,
                new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(19, 38, 66), new Color(6, 16, 32), new Color(4, 10, 23)}));
            g.fill(new RoundRectangle2D.Float(2, 2, width - 8, height - 13, 26, 26));
            g.setStroke(new BasicStroke(1.4f));
            g.setColor(new Color(71, 215, 255, 125));
            g.draw(new RoundRectangle2D.Float(2.5f, 2.5f, width - 9, height - 14, 25, 25));
            g.setColor(new Color(255, 255, 255, 25));
            g.draw(new RoundRectangle2D.Float(6, 6, width - 16, height - 22, 22, 22));

            g.setStroke(new BasicStroke(2.4f));
            g.setColor(CYAN);
            int left = 17, right = (int) width - 22, top = 17, bottom = (int) height - 28;
            g.drawLine(left, top + 15, left, top); g.drawLine(left, top, left + 24, top);
            g.drawLine(right - 24, top, right, top); g.drawLine(right, top, right, top + 15);
            g.drawLine(left, bottom - 15, left, bottom); g.drawLine(left, bottom, left + 24, bottom);
            g.drawLine(right - 24, bottom, right, bottom); g.drawLine(right, bottom - 15, right, bottom);
            g.dispose();
        }
    }

    static final class GameButton extends JButton {
        private final ButtonStyle style;
        private final Color accent;
        private final Color top;
        private final Color bottom;

        GameButton(String text, ButtonStyle style) {
            super(text);
            this.style = style;
            switch (style) {
                case EQUALS -> { accent = new Color(56, 235, 255); top = new Color(16, 153, 190); bottom = new Color(5, 69, 111); }
                case DANGER -> { accent = new Color(255, 91, 135); top = new Color(137, 43, 75); bottom = new Color(62, 17, 43); }
                case OPERATOR -> { accent = new Color(255, 181, 71); top = new Color(130, 78, 31); bottom = new Color(59, 37, 22); }
                case FUNCTION -> { accent = new Color(135, 139, 255); top = new Color(49, 58, 111); bottom = new Color(22, 27, 62); }
                case ACTION -> { accent = CYAN; top = new Color(28, 73, 104); bottom = new Color(12, 34, 59); }
                default -> { accent = new Color(105, 193, 231); top = new Color(42, 60, 85); bottom = new Color(19, 29, 49); }
            }
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(TEXT);
            setFont(new Font(Font.SANS_SERIF, Font.BOLD, 19));
            setPreferredSize(new Dimension(100, 66));
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            int press = getModel().isPressed() ? 5 : 0;
            int faceHeight = height - 10;
            float arc = 19f;

            if (getModel().isRollover() && !getModel().isPressed()) {
                g.setPaint(new RadialGradientPaint(new Point2D.Float(width / 2f, height / 2f), width * 0.62f,
                    new float[]{0f, 1f}, new Color[]{withAlpha(accent, 65), withAlpha(accent, 0)}));
                g.fillRect(0, 0, width, height);
            }

            g.setColor(new Color(0, 0, 0, 175));
            g.fill(new RoundRectangle2D.Float(3, 8, width - 6, height - 7, arc, arc));
            g.setColor(bottom.darker());
            g.fill(new RoundRectangle2D.Float(2, 4 + press, width - 4, faceHeight - press, arc, arc));

            g.setPaint(new LinearGradientPaint(0, 1 + press, 0, faceHeight + press,
                new float[]{0f, 0.48f, 1f}, new Color[]{top.brighter(), top, bottom}));
            g.fill(new RoundRectangle2D.Float(2, 1 + press, width - 4, faceHeight - 2, arc, arc));

            g.setStroke(new BasicStroke(getModel().isRollover() ? 1.8f : 1.1f));
            g.setColor(withAlpha(accent, getModel().isRollover() ? 235 : 120));
            g.draw(new RoundRectangle2D.Float(2.5f, 1.5f + press, width - 5, faceHeight - 3, arc, arc));
            g.setColor(new Color(255, 255, 255, style == ButtonStyle.NUMBER ? 28 : 45));
            g.draw(new RoundRectangle2D.Float(5, 4 + press, width - 10, Math.max(12, faceHeight * 0.46f), 15, 15));

            String text = getText();
            g.setFont(getFont());
            FontMetrics metrics = g.getFontMetrics();
            int x = (width - metrics.stringWidth(text)) / 2;
            int y = (faceHeight - metrics.getHeight()) / 2 + metrics.getAscent() + press + 1;
            g.setColor(new Color(0, 0, 0, 170));
            g.drawString(text, x + 1, y + 2);
            g.setColor(style == ButtonStyle.OPERATOR || style == ButtonStyle.EQUALS ? Color.WHITE : TEXT);
            g.drawString(text, x, y);
            g.dispose();
        }

        private static Color withAlpha(Color color, int alpha) {
            return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
        }
    }
}

