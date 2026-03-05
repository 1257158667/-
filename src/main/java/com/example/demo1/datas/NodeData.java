package com.example.demo1.datas;

import com.example.demo1.nodes.Node;
import com.example.demo1.sets.QSetManager;
import com.google.gson.annotations.Expose;

import java.util.*;

public class NodeData {
    @Expose
    private String id;
    @Expose
    private String type;
    @Expose
    private String name;
    @Expose
    private double x;
    @Expose
    private double y;
    @Expose
    private List<String> uponNodeIds;
    @Expose
    private List<String> downNodeIds;
    @Expose
    private boolean isDownNodeVisible;
    @Expose
    private boolean isFlowChartVisible;
    @Expose
    private String flowChartsIds;
    @Expose
    private String flowChartsText;
    @Expose
    private String QflowChartsIds;
    @Expose
    private String QSetsNames;
    @Expose
    private String QSetsTexts;
    @Expose
    private String QSetsImagePaths;


    public NodeData(String id, String name, String type, double x, double y, String uponNodeIds, String downNodeIds, boolean isDownNodesVisible) {
        setId(id);
        setName(name);
        setType(type);
        setX(x);
        setY(y);
        setIsDownNodeVisible(isDownNodesVisible);

        // 上、下层节点列表在文件中为“通过逗号分隔的字符串”
        setUponNodeIds_fromFile(uponNodeIds);
        setDownNodeIds_fromFile(downNodeIds);

        this.flowChartsIds = null;
        this.flowChartsText = null;
    }

    // getters and setters
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public boolean getIsFlowChartVisible() {
        return isFlowChartVisible;
    }

    public void setIsFlowChartVisible(boolean flowChartVisible) {
        isFlowChartVisible = flowChartVisible;
    }

    public boolean getIsDownNodeVisible() {
        return isDownNodeVisible;
    }

    public void setIsDownNodeVisible(boolean downNodeVisible) {
        isDownNodeVisible = downNodeVisible;
    }

    public String getFlowChartsIds() {
        return flowChartsIds;
    }

    // 接收多个流程图的总 ID 字符串
    public void setFlowChartsIds(String flowChartsIds) {
        this.flowChartsIds = flowChartsIds;
    }

    public String getFlowChartsText() {
        return flowChartsText;
    }

    // 接收多个流程图的总字符串
    public void setFlowChartsText_fromFlowChartsData(String flowChartsText) {
        this.flowChartsText = flowChartsText;
    }

    public List<String> getUponNodeIds() {
        return uponNodeIds;
    }

    // 文件读取：：：从文件中以逗号分隔的字符串读取各上层节点 id
    public void setUponNodeIds_fromFile(String uponNodeIds) {
        this.uponNodeIds = Arrays.asList(uponNodeIds.split(","));
    }

    public List<String> getDownNodeIds() {
        return downNodeIds;
    }

    // 文件读取：：：从文件中以逗号分隔的字符串读取各下层节点 id
    public void setDownNodeIds_fromFile(String downNodeIds) {
        this.downNodeIds = Arrays.asList(downNodeIds.split(","));
    }

    public String getQflowChartsIds() {
        return QflowChartsIds;
    }

    public void setQflowChartsIds(String qflowChartsIds) {
        QflowChartsIds = qflowChartsIds;
    }

    public String getQSetsNames() {
        return QSetsNames;
    }

    public void setQSetsNames(String QSetsNames) {
        this.QSetsNames = QSetsNames;
    }

    public String getQSetsTexts() {
        return QSetsTexts;
    }

    public void setQSetsTexts(String QSetsTexts) {
        this.QSetsTexts = QSetsTexts;
    }

    public String getQSetsImagePaths() {
        return QSetsImagePaths;
    }

    public void setQSetsImagePaths(String QSetsImagePaths) {
        this.QSetsImagePaths = QSetsImagePaths;
    }
}