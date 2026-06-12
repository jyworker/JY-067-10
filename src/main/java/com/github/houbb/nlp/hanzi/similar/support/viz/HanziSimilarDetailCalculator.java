package com.github.houbb.nlp.hanzi.similar.support.viz;

import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilar;
import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilarContext;
import com.github.houbb.nlp.hanzi.similar.bs.HanziSimilarBs;
import com.github.houbb.nlp.hanzi.similar.support.similar.HanziSimilarContext;

import java.util.ArrayList;
import java.util.List;

/**
 * 汉字相似度详情计算服务
 *
 * @author binbin.hou
 * @since 1.5.0
 */
public class HanziSimilarDetailCalculator {

    private final HanziSimilarBs hanziSimilarBs;

    public HanziSimilarDetailCalculator(HanziSimilarBs hanziSimilarBs) {
        this.hanziSimilarBs = hanziSimilarBs;
    }

    public static HanziSimilarDetailCalculator newInstance(HanziSimilarBs hanziSimilarBs) {
        return new HanziSimilarDetailCalculator(hanziSimilarBs);
    }

    /**
     * 计算两个汉字的相似度详情
     *
     * @param charOne 第一个汉字
     * @param charTwo 第二个汉字
     * @return 相似度详情
     */
    public HanziSimilarDetail calculate(char charOne, char charTwo) {
        String charOneStr = String.valueOf(charOne);
        String charTwoStr = String.valueOf(charTwo);

        IHanziSimilarContext context = buildContext(charOneStr, charTwoStr);

        List<SimilarDimensionScore> dimensionScores = new ArrayList<SimilarDimensionScore>();

        double bihuashuWeighted = context.bihuashuSimilar().similar(context, charOneStr, charTwoStr);
        double bihuashuRate = context.bihuashuRate();
        double bihuashuRaw = bihuashuRate > 0 ? bihuashuWeighted / bihuashuRate : 0;
        dimensionScores.add(new SimilarDimensionScore("笔画数", bihuashuRaw, bihuashuRate));

        double jiegouWeighted = context.jiegouSimilar().similar(context, charOneStr, charTwoStr);
        double jiegouRate = context.jiegouRate();
        double jiegouRaw = jiegouRate > 0 ? jiegouWeighted / jiegouRate : 0;
        dimensionScores.add(new SimilarDimensionScore("结构", jiegouRaw, jiegouRate));

        double bushouWeighted = context.bushouSimilar().similar(context, charOneStr, charTwoStr);
        double bushouRate = context.bushouRate();
        double bushouRaw = bushouRate > 0 ? bushouWeighted / bushouRate : 0;
        dimensionScores.add(new SimilarDimensionScore("部首", bushouRaw, bushouRate));

        double sijiaoWeighted = context.sijiaoSimilar().similar(context, charOneStr, charTwoStr);
        double sijiaoRate = context.sijiaoRate();
        double sijiaoRaw = sijiaoRate > 0 ? sijiaoWeighted / sijiaoRate : 0;
        dimensionScores.add(new SimilarDimensionScore("四角编码", sijiaoRaw, sijiaoRate));

        double pinyinWeighted = context.pinyinSimilar().similar(context, charOneStr, charTwoStr);
        double pinyinRate = context.pinyinRate();
        double pinyinRaw = pinyinRate > 0 ? pinyinWeighted / pinyinRate : 0;
        dimensionScores.add(new SimilarDimensionScore("拼音", pinyinRaw, pinyinRate));

        double chaiziWeighted = context.chaiziSimiar().similar(context, charOneStr, charTwoStr);
        double chaiziRate = context.chaiziRate();
        double chaiziRaw = chaiziRate > 0 ? chaiziWeighted / chaiziRate : 0;
        dimensionScores.add(new SimilarDimensionScore("拆字", chaiziRaw, chaiziRate));

        double totalWeight = context.bihuashuRate() + context.jiegouRate() + context.bushouRate()
                + context.sijiaoRate() + context.pinyinRate() + context.chaiziRate();

        double totalScore = bihuashuWeighted + jiegouWeighted + bushouWeighted
                + sijiaoWeighted + pinyinWeighted + chaiziWeighted;

        double totalSimilarity = totalScore / totalWeight;

        double maxWeightedScore = findMaxWeightedScore(dimensionScores);

        HanziSimilarDetail detail = new HanziSimilarDetail();
        detail.setCharOne(charOneStr);
        detail.setCharTwo(charTwoStr);
        detail.setTotalSimilarity(totalSimilarity);
        detail.setDimensionScores(dimensionScores);
        detail.setMaxWeightedScore(maxWeightedScore);

        return detail;
    }

    private IHanziSimilarContext buildContext(String charOne, String charTwo) {
        HanziSimilarContext context = new HanziSimilarContext();
        context.charOne(charOne);
        context.charTwo(charTwo);

        context.bihuashuData(hanziSimilarBs.bihuashuData());
        context.bihuashuSimilar(hanziSimilarBs.bihuashuSimilar());
        context.bihuashuRate(hanziSimilarBs.bihuashuRate());

        context.jiegouData(hanziSimilarBs.jiegouData());
        context.jiegouRate(hanziSimilarBs.jiegouRate());
        context.jiegouSimilar(hanziSimilarBs.jiegouSimilar());

        context.bushouData(hanziSimilarBs.bushouData());
        context.bushouSimilar(hanziSimilarBs.bushouSimilar());
        context.bushouRate(hanziSimilarBs.bushouRate());

        context.sijiaoData(hanziSimilarBs.sijiaoData());
        context.sijiaoRate(hanziSimilarBs.sijiaoRate());
        context.sijiaoSimilar(hanziSimilarBs.sijiaoSimilar());

        context.pinyinRate(hanziSimilarBs.pinyinRate());
        context.pinyinSimilar(hanziSimilarBs.pinyinSimilar());

        context.chaiziRate(hanziSimilarBs.chaiziRate());
        context.chaiziSimiar(hanziSimilarBs.chaiziSimilar());

        context.userDefineData(hanziSimilarBs.userDefineData());

        return context;
    }

    private double findMaxWeightedScore(List<SimilarDimensionScore> dimensionScores) {
        double max = 0;
        for (SimilarDimensionScore score : dimensionScores) {
            if (score.getWeightedScore() > max) {
                max = score.getWeightedScore();
            }
        }
        return max;
    }

}
