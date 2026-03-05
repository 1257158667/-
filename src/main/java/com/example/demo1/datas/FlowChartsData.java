package com.example.demo1.datas;

import com.example.demo1.nodes.FlowChart;
import com.example.demo1.sets.QSetManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FlowChartsData {
    private List<String> ids;         // 存储所有 FlowChart 的 ID
    private List<String> textStrings; // 存储每个 FlowChart 的 Text 拼接字符串

    // 文件读取：：：
    private List<String> QFlowChartIds;
    private List<String> QSetsNames;
    private List<String> QSetsTexts;
    private List<String> QSetsImagePaths;


    public FlowChartsData(List<FlowChart> flowCharts) {
        this.ids = new ArrayList<>();
        this.textStrings = new ArrayList<>();
        this.QFlowChartIds = new ArrayList<>();
        this.QSetsNames = new ArrayList<>();
        this.QSetsTexts = new ArrayList<>();
        this.QSetsImagePaths = new ArrayList<>();

        for (FlowChart fc : flowCharts) {
            // 提取 ID 并调用 setIds_fromFlowChart
            this.setIds_fromFlowChart(fc.get_Id());

            // 提取文本并转换为以 "￥" 分隔的字符串，调用 setTextStrings_fromFlowChart
            this.setTextStrings_fromFlowChart(fc.getTexts_2FlowChartsData());

            // 提取各流程图题目集
            this.setQFlowChartIds_fromFlowChart(fc.getQFlowChartId_2FlowChartsData());
            this.setQSetsNames_fromFlowChart(fc.getQSetsName_2FlowChartsData());
            this.setQSetsTexts_fromFlowChart(fc.getQSetsText_2FlowChartsData());
            this.setQSetsImagePaths_fromFlowChart(fc.getQSetsImagePath_2FlowChartsData());
        }
    }

    // 文件读取：：：从 NodeData 重构流程图数据
    public FlowChartsData(String ids, String textStrings, String QIds, String QNames, String QTexts, String QImagePaths) {
        this.ids = Arrays.asList(ids.split(","));
        this.textStrings = Arrays.asList(textStrings.split("￥"));
        this.QFlowChartIds = Arrays.asList(QIds.split(","));
        this.QSetsNames = Arrays.asList(QNames.split("￥"));
        this.QSetsTexts = Arrays.asList(QTexts.split("￥"));
        this.QSetsImagePaths = Arrays.asList(QImagePaths.split("￥"));
    }

    // getters and setters
    public List<String> getIds() {
        return ids;
    }

    // 将各流程图 id 合并为以逗号分隔的字符串
    public String get_Ids_2NodeData() {
        return String.join(",", ids);
    }

    // 将各流程图 id 整合为 List
    public void setIds_fromFlowChart(String id) {
        this.ids.add(id);
    }

    public List<String> getText() {
        return textStrings;
    }

    // 将各流程图的文本框字符串合并为以 ￥ 分隔的字符串
    public String getText_2NodeData() {
        return String.join("￥", textStrings);
    }

    // 将各流程图的文本框字符串整合为 List
    public void setTextStrings_fromFlowChart(String textString) {
        this.textStrings.add(textString);
    }

    //
    public void setQFlowChartIds_fromFlowChart(String QFlowChartId) {
        this.QFlowChartIds.add(QFlowChartId);
    }

    //
    public String getQFlowChartIds_2NodeData() {
        return String.join(",", QFlowChartIds);
    }

    public List<String> getQFlowChartIds() {
        return QFlowChartIds;
    }

    //
    public String getQSetsImagePaths_2NodeData() {
        return String.join("￥", QSetsImagePaths);
    }

    public List<String> getQSetsImagePaths() {
        return QSetsImagePaths;
    }

    //
    public void setQSetsImagePaths_fromFlowChart(String QSetsImagePath) {
        this.QSetsImagePaths.add(QSetsImagePath);
    }

    public String getQSetsTexts_2NodeData() {
        return String.join("￥", QSetsTexts);
    }

    public List<String> getQSetsTexts() {
        return QSetsTexts;
    }

    //
    public void setQSetsTexts_fromFlowChart(String QSetsText) {
        this.QSetsTexts.add(QSetsText);
    }

    public String getQSetsNames_2NodeData() {
        return String.join("￥", QSetsNames);
    }

    public List<String> getQSetsNames() {
        return QSetsNames;
    }

    //
    public void setQSetsNames_fromFlowChart(String QSetsName) {
        this.QSetsNames.add(QSetsName);
    }
}
