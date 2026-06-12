package com.github.houbb.nlp.hanzi.similar.support.viz;

import java.util.List;

/**
 * 汉字相似度详情结果
 *
 * @author binbin.hou
 * @since 1.5.0
 */
public class HanziSimilarDetail {

    /**
     * 第一个汉字
     */
    private String charOne;

    /**
     * 第二个汉字
     */
    private String charTwo;

    /**
     * 总体相似度
     */
    private double totalSimilarity;

    /**
     * 各维度得分列表
     */
    private List<SimilarDimensionScore> dimensionScores;

    /**
     * 加权得分的最大值（用于归一化显示）
     */
    private double maxWeightedScore;

    public HanziSimilarDetail() {
    }

    public String getCharOne() {
        return charOne;
    }

    public void setCharOne(String charOne) {
        this.charOne = charOne;
    }

    public String getCharTwo() {
        return charTwo;
    }

    public void setCharTwo(String charTwo) {
        this.charTwo = charTwo;
    }

    public double getTotalSimilarity() {
        return totalSimilarity;
    }

    public void setTotalSimilarity(double totalSimilarity) {
        this.totalSimilarity = totalSimilarity;
    }

    public List<SimilarDimensionScore> getDimensionScores() {
        return dimensionScores;
    }

    public void setDimensionScores(List<SimilarDimensionScore> dimensionScores) {
        this.dimensionScores = dimensionScores;
    }

    public double getMaxWeightedScore() {
        return maxWeightedScore;
    }

    public void setMaxWeightedScore(double maxWeightedScore) {
        this.maxWeightedScore = maxWeightedScore;
    }

}
