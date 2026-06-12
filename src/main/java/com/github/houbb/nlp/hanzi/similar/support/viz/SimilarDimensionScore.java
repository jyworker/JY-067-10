package com.github.houbb.nlp.hanzi.similar.support.viz;

/**
 * 单个维度的得分信息
 *
 * @author binbin.hou
 * @since 1.5.0
 */
public class SimilarDimensionScore {

    /**
     * 维度名称
     */
    private String dimensionName;

    /**
     * 原始得分（0-1）
     */
    private double rawScore;

    /**
     * 权重
     */
    private double weight;

    /**
     * 加权得分 = 原始得分 * 权重
     */
    private double weightedScore;

    public SimilarDimensionScore() {
    }

    public SimilarDimensionScore(String dimensionName, double rawScore, double weight) {
        this.dimensionName = dimensionName;
        this.rawScore = rawScore;
        this.weight = weight;
        this.weightedScore = rawScore * weight;
    }

    public String getDimensionName() {
        return dimensionName;
    }

    public void setDimensionName(String dimensionName) {
        this.dimensionName = dimensionName;
    }

    public double getRawScore() {
        return rawScore;
    }

    public void setRawScore(double rawScore) {
        this.rawScore = rawScore;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getWeightedScore() {
        return weightedScore;
    }

    public void setWeightedScore(double weightedScore) {
        this.weightedScore = weightedScore;
    }

}
