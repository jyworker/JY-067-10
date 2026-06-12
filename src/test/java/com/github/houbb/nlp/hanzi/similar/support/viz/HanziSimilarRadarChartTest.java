package com.github.houbb.nlp.hanzi.similar.support.viz;

import com.github.houbb.nlp.hanzi.similar.bs.HanziSimilarBs;
import org.junit.Test;

import java.io.File;
import java.util.List;

/**
 * 汉字相似度雷达图测试
 *
 * @author binbin.hou
 * @since 1.5.0
 */
public class HanziSimilarRadarChartTest {

    @Test
    public void detailCalculatorTest() {
        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .jiegouRate(10)
                .sijiaoRate(8)
                .bushouRate(6)
                .bihuashuRate(2)
                .pinyinRate(1)
                .chaiziRate(8)
                .init();

        HanziSimilarDetailCalculator calculator = HanziSimilarDetailCalculator.newInstance(bs);
        HanziSimilarDetail detail = calculator.calculate('末', '未');

        System.out.println("汉字1: " + detail.getCharOne());
        System.out.println("汉字2: " + detail.getCharTwo());
        System.out.println("总相似度: " + detail.getTotalSimilarity());

        List<SimilarDimensionScore> scores = detail.getDimensionScores();
        for (SimilarDimensionScore score : scores) {
            System.out.printf("%s: 原始=%.4f, 权重=%.1f, 加权=%.4f%n",
                    score.getDimensionName(),
                    score.getRawScore(),
                    score.getWeight(),
                    score.getWeightedScore());
        }
    }

    @Test
    public void generatePngTest() throws Exception {
        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .jiegouRate(10)
                .sijiaoRate(8)
                .bushouRate(6)
                .bihuashuRate(2)
                .pinyinRate(1)
                .chaiziRate(8)
                .init();

        HanziSimilarDetailCalculator calculator = HanziSimilarDetailCalculator.newInstance(bs);
        HanziSimilarDetail detail = calculator.calculate('末', '未');

        HanziSimilarRadarChart chart = new HanziSimilarRadarChart();

        File outputDir = new File("target/test-charts");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }

        File pngFile = new File(outputDir, "similar-radar.png");
        chart.generatePng(detail, pngFile);
        System.out.println("PNG 文件已生成: " + pngFile.getAbsolutePath());
    }

    @Test
    public void generateSvgTest() throws Exception {
        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .jiegouRate(10)
                .sijiaoRate(8)
                .bushouRate(6)
                .bihuashuRate(2)
                .pinyinRate(1)
                .chaiziRate(8)
                .init();

        HanziSimilarDetailCalculator calculator = HanziSimilarDetailCalculator.newInstance(bs);
        HanziSimilarDetail detail = calculator.calculate('末', '未');

        HanziSimilarRadarChart chart = new HanziSimilarRadarChart();

        File outputDir = new File("target/test-charts");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }

        File svgFile = new File(outputDir, "similar-radar.svg");
        chart.generateSvg(detail, svgFile);
        System.out.println("SVG 文件已生成: " + svgFile.getAbsolutePath());
    }

}
