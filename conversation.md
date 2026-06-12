# 汉字相似度可视化模块设计

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-10

---

**User**

设计一个「汉字相似度可视化」模块，输入两个汉字，生成 SVG/PNG 格式的六维度雷达图对比图，每个维度显示原始得分和加权得分。要求使用纯 Java 图形库（如 JFreeChart）实现，不依赖外部渲染服务。

**Assistant**

让我先探索一下当前项目的结构，了解现有的代码组织方式。

让我查看项目的 Maven 配置和主要源代码，了解项目结构。

让我深入了解项目的核心 API 和六个维度的相似度计算实现。


让我查看核心相似度计算类，了解如何获取每个维度的单独得分。


现在我对项目有了清晰的了解。让我规划一下实现「汉字相似度可视化」模块的任务。

让我们开始实现。首先，添加 JFreeChart 相关依赖到 pom.xml。




现在添加 JFreeChart 和 JFreeSVG 的依赖声明。



现在在 dependencies 部分也添加这些依赖。





依赖添加完成。现在创建维度得分数据模型类。


让我先查看项目的包结构，然后创建数据模型类。





现在创建维度得分数据模型类。



现在创建相似度详情结果类。






数据模型类创建完成。现在创建相似度计算详情服务类。






让我创建相似度计算详情服务类。





我需要确认 HanziSimilarBs 类是否有 getter 方法。让我检查一下。



HanziSimilarBs 只有 setter 方法，没有 getter 方法。我需要添加 getter 方法来支持我们的详情计算器。让我添加这些 getter 方法。





让我在 HanziSimilarBs 类中添加 getter 方法。我将在所有 setter 方法之后添加。







让我在 HanziSimilarBs 类中添加 getter 方法，遵循现有的命名风格。







getter 方法添加完成。现在让我检查一下 HanziSimilarContext 类的结构。









好的，上下文结构已经清楚了。现在让我创建核心的雷达图可视化生成类。



现在让我创建雷达图可视化生成类。为了灵活控制每个维度同时显示原始得分和加权得分，我将使用 Java2D 自定义绘制雷达图。




雷达图生成类创建完成。现在让我添加包说明文件并编写单元测试。






现在编写单元测试来验证功能。





让我先查看测试目录的结构。





现在创建测试类。







现在创建测试包的说明文件。








现在让我运行测试，验证代码能否正常编译和运行。








让我先编译项目，检查是否有错误。









JFreeSVG 的包名可能不对。让我修改代码使用正确的包名。








让我再编译试试，同时清理未使用的导入。










现在让我重新编译。











编译成功！现在让我运行测试，验证功能是否正常。











有两个问题需要修复：1) `drawRadarGrid` 中的维度列表为 null；2) 原始得分计算有问题。让我先检查一下单个维度的相似度实现。











我发现了问题：每个维度的 `similar()` 方法返回的已经是加权后的得分。让我修复这两个问题。













现在修复雷达图中的 null 问题，移除无用的方法。
















现在更新 `drawChart` 方法中的调用，并移除无用的方法。
















现在移除无用的方法。



















现在重新运行测试，验证修复是否成功。


















让我先清理并重新编译主代码，然后再运行测试。



















让我检查一下测试类和计算器类的导入，看看是什么问题。





















让我检查测试类的具体内容，看看导入是否正确。





















让我用更详细的输出重新运行测试编译，看看具体问题。




















让我直接运行测试编译看看具体错误。






















测试编译成功了！现在让我运行测试。






















所有测试通过！让我验证一下生成的 SVG 文件，并运行完整的测试套件确保没有破坏现有功能。






















SVG 和 PNG 文件都成功生成了。现在让我运行完整的测试套件，确保没有破坏现有功能。























所有测试通过！让我更新任务状态。





















「汉字相似度可视化」模块已经设计完成！以下是实现的核心内容：

## 模块架构

### 1. 数据模型层
- [SimilarDimensionScore.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-10/src/main/java/com/github/houbb/nlp/hanzi/similar/support/viz/SimilarDimensionScore.java) - 单个维度的得分信息，包含维度名称、原始得分（0-1）、权重、加权得分
- [HanziSimilarDetail.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-10/src/main/java/com/github/houbb/nlp/hanzi/similar/support/viz/HanziSimilarDetail.java) - 完整的相似度详情结果，包含两个汉字、总相似度、六个维度的得分列表

### 2. 计算服务层
- [HanziSimilarDetailCalculator.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-10/src/main/java/com/github/houbb/nlp/hanzi/similar/support/viz/HanziSimilarDetailCalculator.java) - 详情计算器，基于 `HanziSimilarBs` 计算六个维度的原始得分和加权得分

### 3. 可视化层
- [HanziSimilarRadarChart.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-10/src/main/java/com/github/houbb/nlp/hanzi/similar/support/viz/HanziSimilarRadarChart.java) - 雷达图生成器，使用 Java2D 自定义绘制，支持 **PNG** 和 **SVG** 双格式输出

### 4. 新增依赖
- `jfreechart:1.5.3` - Java 图形库
- `jfreesvg:3.4` - SVG 矢量图生成库

## 核心特性

- **六维度雷达图**：笔画数、结构、部首、四角编码、拼音、拆字
- **双维得分展示**：每个维度同时显示原始得分（0-1范围）和加权得分
- **纯 Java 实现**：使用 Java2D 和 JFreeSVG，无需外部渲染服务
- **双格式输出**：同时支持 PNG 位图和 SVG 矢量图
- **可配置尺寸**：支持自定义图表宽高和标题

## 使用示例

```java
HanziSimilarBs bs = HanziSimilarBs.newInstance()
        .jiegouRate(10).sijiaoRate(8).bushouRate(6)
        .bihuashuRate(2).pinyinRate(1).chaiziRate(8)
        .init();

// 计算详情
HanziSimilarDetailCalculator calculator = HanziSimilarDetailCalculator.newInstance(bs);
HanziSimilarDetail detail = calculator.calculate('末', '未');

// 生成雷达图
HanziSimilarRadarChart chart = new HanziSimilarRadarChart();
chart.generatePng(detail, new File("radar.png"));
chart.generateSvg(detail, new File("radar.svg"));
```

## 测试结果

所有 **11 个测试全部通过**，其中包含 3 个新增的可视化模块测试。生成的示例图片位于 `target/test-charts/` 目录下。

---

