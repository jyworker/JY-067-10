package com.github.houbb.nlp.hanzi.similar.support.viz;

import org.jfree.graphics2d.svg.SVGGraphics2D;
import org.jfree.graphics2d.svg.SVGUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.List;

/**
 * 汉字相似度雷达图生成器
 * 使用 Java2D 自定义绘制六维度雷达图
 * 每个维度显示原始得分和加权得分
 *
 * @author binbin.hou
 * @since 1.5.0
 */
public class HanziSimilarRadarChart {

    private static final int DEFAULT_WIDTH = 800;
    private static final int DEFAULT_HEIGHT = 600;
    private static final int RADAR_RADIUS = 200;
    private static final int GRID_LEVELS = 5;
    private static final int LABEL_DISTANCE = 30;

    private static final Color COLOR_RAW_SCORE = new Color(51, 102, 204);
    private static final Color COLOR_WEIGHTED_SCORE = new Color(204, 51, 51);
    private static final Color COLOR_GRID = new Color(200, 200, 200);
    private static final Color COLOR_TEXT = new Color(50, 50, 50);
    private static final Color COLOR_TITLE = new Color(30, 30, 30);

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.00");

    private int width;
    private int height;
    private String title;

    public HanziSimilarRadarChart() {
        this.width = DEFAULT_WIDTH;
        this.height = DEFAULT_HEIGHT;
        this.title = "汉字相似度六维度雷达图";
    }

    public HanziSimilarRadarChart(int width, int height) {
        this.width = width;
        this.height = height;
        this.title = "汉字相似度六维度雷达图";
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 生成 PNG 格式的雷达图
     *
     * @param detail 相似度详情
     * @param outputFile 输出文件
     * @throws IOException IO异常
     */
    public void generatePng(HanziSimilarDetail detail, File outputFile) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        setupGraphics(g2d);
        drawChart(g2d, detail);
        g2d.dispose();
        ImageIO.write(image, "PNG", outputFile);
    }

    /**
     * 生成 SVG 格式的雷达图
     *
     * @param detail 相似度详情
     * @param outputFile 输出文件
     * @throws IOException IO异常
     */
    public void generateSvg(HanziSimilarDetail detail, File outputFile) throws IOException {
        SVGGraphics2D g2 = new SVGGraphics2D(width, height);
        setupGraphics(g2);
        drawChart(g2, detail);
        SVGUtils.writeToSVG(outputFile, g2.getSVGElement());
    }

    private void setupGraphics(Graphics2D g2d) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
    }

    private void drawChart(Graphics2D g2d, HanziSimilarDetail detail) {
        int centerX = width / 2;
        int centerY = height / 2 + 20;

        drawTitle(g2d, detail);
        drawRadarGrid(g2d, centerX, centerY, detail);
        drawWeightedPolygon(g2d, centerX, centerY, detail);
        drawDimensionLabels(g2d, centerX, centerY, detail);
        drawLegend(g2d, detail);
    }

    private void drawTitle(Graphics2D g2d, HanziSimilarDetail detail) {
        g2d.setColor(COLOR_TITLE);
        Font titleFont = new Font("SansSerif", Font.BOLD, 20);
        g2d.setFont(titleFont);
        FontMetrics fm = g2d.getFontMetrics();
        int titleWidth = fm.stringWidth(title);
        g2d.drawString(title, (width - titleWidth) / 2, 35);

        String subtitle = String.format("%s 与 %s 的相似度：%.2f%%",
                detail.getCharOne(), detail.getCharTwo(),
                detail.getTotalSimilarity() * 100);
        Font subtitleFont = new Font("SansSerif", Font.PLAIN, 14);
        g2d.setFont(subtitleFont);
        fm = g2d.getFontMetrics();
        int subtitleWidth = fm.stringWidth(subtitle);
        g2d.drawString(subtitle, (width - subtitleWidth) / 2, 60);
    }

    private void drawRadarGrid(Graphics2D g2d, int centerX, int centerY, HanziSimilarDetail detail) {
        List<SimilarDimensionScore> dimensions = detail.getDimensionScores();
        int n = dimensions.size();

        g2d.setColor(COLOR_GRID);
        g2d.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        for (int level = 1; level <= GRID_LEVELS; level++) {
            double radius = (double) RADAR_RADIUS * level / GRID_LEVELS;
            Polygon polygon = new Polygon();
            for (int i = 0; i < n; i++) {
                double angle = getAngle(i, n);
                int x = (int) (centerX + radius * Math.cos(angle));
                int y = (int) (centerY + radius * Math.sin(angle));
                polygon.addPoint(x, y);
            }
            g2d.drawPolygon(polygon);
        }

        g2d.setStroke(new BasicStroke(1.5f));
        for (int i = 0; i < n; i++) {
            double angle = getAngle(i, n);
            int x = (int) (centerX + RADAR_RADIUS * Math.cos(angle));
            int y = (int) (centerY + RADAR_RADIUS * Math.sin(angle));
            g2d.drawLine(centerX, centerY, x, y);
        }
    }

    private void drawWeightedPolygon(Graphics2D g2d, int centerX, int centerY, HanziSimilarDetail detail) {
        List<SimilarDimensionScore> scores = detail.getDimensionScores();
        int n = scores.size();

        double maxWeight = getMaxWeight(scores);

        Polygon polygon = new Polygon();
        int[] xPoints = new int[n];
        int[] yPoints = new int[n];

        for (int i = 0; i < n; i++) {
            double angle = getAngle(i, n);
            double normalizedScore = scores.get(i).getWeightedScore() / maxWeight;
            double radius = RADAR_RADIUS * normalizedScore;
            xPoints[i] = (int) (centerX + radius * Math.cos(angle));
            yPoints[i] = (int) (centerY + radius * Math.sin(angle));
            polygon.addPoint(xPoints[i], yPoints[i]);
        }

        g2d.setColor(new Color(204, 51, 51, 40));
        g2d.fillPolygon(polygon);

        g2d.setColor(COLOR_WEIGHTED_SCORE);
        g2d.setStroke(new BasicStroke(2.0f));
        g2d.drawPolygon(polygon);

        for (int i = 0; i < n; i++) {
            g2d.setColor(COLOR_WEIGHTED_SCORE);
            g2d.fillOval(xPoints[i] - 4, yPoints[i] - 4, 8, 8);
            g2d.setColor(Color.WHITE);
            g2d.fillOval(xPoints[i] - 2, yPoints[i] - 2, 4, 4);
        }
    }

    private void drawDimensionLabels(Graphics2D g2d, int centerX, int centerY, HanziSimilarDetail detail) {
        List<SimilarDimensionScore> scores = detail.getDimensionScores();
        int n = scores.size();

        g2d.setColor(COLOR_TEXT);
        Font labelFont = new Font("SansSerif", Font.PLAIN, 12);
        g2d.setFont(labelFont);
        FontMetrics fm = g2d.getFontMetrics();

        for (int i = 0; i < n; i++) {
            double angle = getAngle(i, n);
            double labelRadius = RADAR_RADIUS + LABEL_DISTANCE;
            int x = (int) (centerX + labelRadius * Math.cos(angle));
            int y = (int) (centerY + labelRadius * Math.sin(angle));

            SimilarDimensionScore score = scores.get(i);
            String name = score.getDimensionName();
            String rawScoreStr = "原始: " + DECIMAL_FORMAT.format(score.getRawScore());
            String weightedScoreStr = "加权: " + DECIMAL_FORMAT.format(score.getWeightedScore());

            int nameWidth = fm.stringWidth(name);
            int rawWidth = fm.stringWidth(rawScoreStr);
            int weightedWidth = fm.stringWidth(weightedScoreStr);
            int maxWidth = Math.max(Math.max(nameWidth, rawWidth), weightedWidth);

            int textX = x - maxWidth / 2;
            int textY = y;

            double cosAngle = Math.cos(angle);
            double sinAngle = Math.sin(angle);

            if (cosAngle > 0.5) {
                textX = x + 5;
            } else if (cosAngle < -0.5) {
                textX = x - maxWidth - 5;
            }

            if (Math.abs(sinAngle) < 0.2) {
                textY = y + 4;
            } else if (sinAngle < 0) {
                textY = y - 10;
            } else {
                textY = y + 20;
            }

            g2d.setColor(COLOR_TITLE);
            Font boldFont = new Font("SansSerif", Font.BOLD, 12);
            g2d.setFont(boldFont);
            g2d.drawString(name, textX, textY);

            g2d.setFont(labelFont);
            g2d.setColor(COLOR_RAW_SCORE);
            g2d.drawString(rawScoreStr, textX, textY + 16);

            g2d.setColor(COLOR_WEIGHTED_SCORE);
            g2d.drawString(weightedScoreStr, textX, textY + 32);

            g2d.setColor(COLOR_TEXT);
        }
    }

    private void drawLegend(Graphics2D g2d, HanziSimilarDetail detail) {
        int legendX = 20;
        int legendY = height - 80;

        g2d.setColor(COLOR_WEIGHTED_SCORE);
        g2d.fillRect(legendX, legendY, 20, 12);
        g2d.setColor(COLOR_TEXT);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.drawString("加权得分 (已归一化)", legendX + 30, legendY + 10);

        List<SimilarDimensionScore> scores = detail.getDimensionScores();
        double totalWeight = 0;
        for (SimilarDimensionScore score : scores) {
            totalWeight += score.getWeight();
        }
        String weightInfo = String.format("总权重: %.1f", totalWeight);
        g2d.drawString(weightInfo, legendX, legendY + 35);
    }

    private double getMaxWeight(List<SimilarDimensionScore> scores) {
        double max = 0;
        for (SimilarDimensionScore score : scores) {
            if (score.getWeight() > max) {
                max = score.getWeight();
            }
        }
        return max;
    }

    private double getAngle(int index, int total) {
        return -Math.PI / 2 + 2 * Math.PI * index / total;
    }

}
