package com.example.demo1.nodes;

import com.example.demo1.datas.FlowChartsData;
import com.example.demo1.sets.QSetManager;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.Alert;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.paint.Color;

import javafx.scene.shape.Line;

import java.util.*;

public class QTypeNode extends Node {
    private List<FlowChart> flowCharts = new ArrayList<>(); // 下属流程图列表
    private List<Line> flowChartLines = new ArrayList<>(); // 存储连接线
    private boolean isFlowChartVisible = true; // 流程图显示状态
    private Line plusHorizontal; // 加号横线
    private Line plusVertical; // 加号竖线

    // 文件读取：：：重建题库
    private List<String> QflowChartsIds;
    private List<String> QSetsnames;
    private List<String> QSetsTexts;
    private List<String> QSetsImagePaths;

    public QTypeNode(ScrollPane scrollPane) {
        super(scrollPane, "QTypeNode");
        setFill(Color.WHITE); // 初始为空心白色
        setStroke(Color.RED); // 边框颜色
        label.setFill(Color.RED); // 字体颜色

        // 首次计算尺寸
        updateNodeSize();

        // 监听文本变化
        label.textProperty().addListener((ObservableValue<? extends String> obs, String oldVal, String newVal) -> {
            updateNodeSize();
        });

        addFlowChartMenuItem();
        addChangeStructureMenuItem();
        initPlusSign();
    }

    public QTypeNode(ScrollPane scrollPane, double x, double y) {
        super(scrollPane, "QTypeNode");
        setFill(Color.WHITE); // 初始为空心白色
        setStroke(Color.RED); // 边框颜色
        label.setFill(Color.RED); // 字体颜色

        // 首次计算尺寸
        updateNodeSize();

        // 监听文本变化
        label.textProperty().addListener((ObservableValue<? extends String> obs, String oldVal, String newVal) -> {
            updateNodeSize();
        });

        addFlowChartMenuItem();
        addChangeStructureMenuItem();
        initPlusSign();

        // 设置坐标
        this.setTranslateX(x);
        this.setTranslateY(y);
        label.setTranslateX(x);
        label.setTranslateY(y);
    }

    // getters and setters
    public List<FlowChart> getFlowCharts() {
        return flowCharts;
    }

    public void setFlowCharts(List<FlowChart> flowCharts) {
        this.flowCharts = flowCharts;
    }

    public boolean getIsFlowChartVisible() {
        return isFlowChartVisible;
    }

    public void setIsFlowChartVisible(boolean flowChartVisible) {
        isFlowChartVisible = flowChartVisible;
    }

    public List<String> getQSetsImagePaths() {
        return QSetsImagePaths;
    }

    public void setQSetsImagePaths(List<String> QSetsImagePaths) {
        this.QSetsImagePaths = QSetsImagePaths;
    }

    public List<String> getQSetsTexts() {
        return QSetsTexts;
    }

    public void setQSetsTexts(List<String> QSetsTexts) {
        this.QSetsTexts = QSetsTexts;
    }

    public List<String> getQSetsnames() {
        return QSetsnames;
    }

    public void setQSetsnames(List<String> QSetsnames) {
        this.QSetsnames = QSetsnames;
    }

    public List<String> getQflowChartsIds() {
        return QflowChartsIds;
    }

    public void setQflowChartsIds(List<String> qflowChartsIds) {
        QflowChartsIds = qflowChartsIds;
    }

    // 重新排列流程图位置
    public void rearrangeFlowCharts() {
        for (int i = 0; i < flowCharts.size(); i++) {
            FlowChart fc = flowCharts.get(i);
            unbindFlowChartPosition(fc);
            bindFlowChartPosition(fc, i);
        }
    }

    // 节点各元素隐藏与显示：：：更新节点样式
    @Override
    protected void updateStyle() {
        if (isDownNodeVisible) {
            setFill(Color.WHITE);
            setStroke(Color.RED);
            label.setFill(Color.RED);
        } else {
            setFill(Color.RED);
            setStroke(Color.RED);
            label.setFill(Color.WHITE);
        }
    }

    // 节点各元素隐藏与显示：：：节点所有元素隐藏与显示
    @Override
    protected void setAllVisible(boolean visible) {
        this.setVisible(visible);
        this.label.setVisible(visible);

        if (isFlowChartVisible && visible) {
            showAllFlowCharts();
        } else if (!isFlowChartVisible && visible) {
            showPlusSign();
        } else {
            hideAllFlowCharts();
            hidePlusSign();
        }
    }

    // 删除流程图：：：解绑指定流程图
    public void unbindFlowChart(FlowChart flowChart) {
        // 移除连接线
        Line targetLine = flowChartLines.stream()
                .filter(line -> line.endXProperty().isEqualTo(flowChart.getHeadNode().translateXProperty().add(60)).get())
                .findFirst()
                .orElse(null);

        if (targetLine != null) {
            parentGroup.getChildren().remove(targetLine);
            flowChartLines.remove(targetLine);
        }

        // 从列表移除
        flowCharts.remove(flowChart);
    }

    // 流程图绘制：：：添加流程图右键菜单项
    private void addFlowChartMenuItem() {
        MenuItem newFlowChart = new MenuItem("new_FlowChart");
        newFlowChart.setOnAction(event -> {
            contextMenu.hide();
            showInsertIndexDialog();
        });
        contextMenu.getItems().add(newFlowChart);
    }

    // 流程图绘制：：：输入插入序号
    private void showInsertIndexDialog() {
        TextInputDialog dialog = new TextInputDialog("0");
        dialog.setTitle("插入流程图");
        dialog.setHeaderText("输入插入位置索引 (0-" + flowCharts.size() + "):");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(indexStr -> {
            try {
                int index = Integer.parseInt(indexStr);
                if (index >= 0 && index <= flowCharts.size()) {
                    handleNewFlowChart(index);
                } else {
                    showAlert("无效位置", "索引超出范围");
                }
            } catch (NumberFormatException e) {
                showAlert("输入错误", "请输入有效数字");
            }
        });
    }

    // 流程图绘制：：：新建流程图
    private void handleNewFlowChart(int insertIndex) {
        FlowChart flowChart = new FlowChart(parentScrollPane);

        // 插入到指定位置
        flowCharts.add(insertIndex, flowChart);

        flowChart.parentQTypeNode = this;
        bindHeadNode(flowChart);
        rearrangeFlowCharts(); // 重新排列所有流程图

        // 更新位置绑定
        for (int i = 0; i < flowCharts.size(); i++) {
            FlowChart fc = flowCharts.get(i);
            unbindFlowChartPosition(fc);
            bindFlowChartPosition(fc, i);
        }
    }

    // 流程图绘制：：：显示警告
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // 流程图绘制：：：绑定流程图相对位置
    private void bindFlowChartPosition(FlowChart flowChart, int index) {
        flowChart.getHeadNode().translateXProperty().unbind();
        flowChart.getHeadNode().translateXProperty().bind(
                this.translateXProperty().add(140 * index)
        );
        flowChart.getHeadNode().translateYProperty().bind(
                this.translateYProperty().add(60)
        );
    }

    // 流程图绘制：：：解绑流程图相对位置
    private void unbindFlowChartPosition(FlowChart flowChart) {
        flowChart.getHeadNode().translateXProperty().unbind();
        flowChart.getHeadNode().translateYProperty().unbind();
    }

    // 流程图绘制：：：绑定连接头节点线段
    void bindHeadNode(FlowChart flowChart) {
        Line line = new Line();
        line.setStroke(Color.RED); // 红色直线
        line.setStrokeWidth(2);

        // 绑定线段位置
        line.startXProperty().bind(this.translateXProperty().add(this.getWidth() / 2));
        line.startYProperty().bind(this.translateYProperty().add(this.getHeight()));
        line.endXProperty().bind(flowChart.getHeadNode().translateXProperty().add(60));
        line.endYProperty().bind(flowChart.getHeadNode().translateYProperty());

        parentGroup.getChildren().add(line);
        flowChartLines.add(line);
    }

    // 下层流程图隐藏与显示：：：初始化加号图形
    private void initPlusSign() {
        // 横线
        plusHorizontal = new Line();
        plusHorizontal.setStroke(Color.RED);
        plusHorizontal.setStrokeWidth(2);
        plusHorizontal.setVisible(false);

        // 竖线
        plusVertical = new Line();
        plusVertical.setStroke(Color.RED);
        plusVertical.setStrokeWidth(2);
        plusVertical.setVisible(false);

        parentGroup.getChildren().addAll(plusHorizontal, plusVertical);

        // 监听位置和尺寸变化以更新加号位置
        translateXProperty().addListener((obs, oldVal, newVal) -> updatePlusSignPosition());
        translateYProperty().addListener((obs, oldVal, newVal) -> updatePlusSignPosition());
        widthProperty().addListener((obs, oldVal, newVal) -> updatePlusSignPosition());
        heightProperty().addListener((obs, oldVal, newVal) -> updatePlusSignPosition());
    }

    // 下层流程图隐藏与显示：：：更新加号位置到节点底部中心
    private void updatePlusSignPosition() {
        double centerX = this.getTranslateX() + this.getWidth() / 2;
        double bottomY = getTranslateY() + getHeight();
        double size = 10;

        // 横线
        plusHorizontal.setStartX(centerX - size);
        plusHorizontal.setStartY(bottomY + size / 2);
        plusHorizontal.setEndX(centerX + size);
        plusHorizontal.setEndY(bottomY + size / 2);

        // 竖线
        plusVertical.setStartX(centerX);
        plusVertical.setStartY(bottomY);
        plusVertical.setEndX(centerX);
        plusVertical.setEndY(bottomY + size);
    }

    // 下层流程图隐藏与显示：：：添加切换按钮到右键菜单
    private void addChangeStructureMenuItem() {
        MenuItem changeStructure = new MenuItem("changeStructure_FlowChart");
        changeStructure.setOnAction(event -> {
            contextMenu.hide();
            toggleFlowChartVisibility();
        });
        contextMenu.getItems().add(changeStructure);
    }

    // 下层流程图隐藏与显示：：：切换流程图可见性
    private void toggleFlowChartVisibility() {
        isFlowChartVisible = !isFlowChartVisible;
        if (isFlowChartVisible) {
            showAllFlowCharts();
            hidePlusSign();
        } else {
            hideAllFlowCharts();
            showPlusSign();
        }
    }

    // 下层流程图隐藏与显示：：：显示所有流程图元素
    private void showAllFlowCharts() {
        for (FlowChart fc : flowCharts) {
            fc.setVisible(true);
        }
        for (Line line : flowChartLines) {
            line.setVisible(true);
        }
    }

    // 下层流程图隐藏与显示：：：隐藏所有流程图元素
    private void hideAllFlowCharts() {
        for (FlowChart fc : flowCharts) {
            fc.setVisible(false);
        }
        for (Line line : flowChartLines) {
            line.setVisible(false);
        }
    }

    // 下层流程图隐藏与显示：：：显示加号
    private void showPlusSign() {
        updatePlusSignPosition();
        plusHorizontal.setVisible(true);
        plusVertical.setVisible(true);
    }

    // 下层流程图隐藏与显示：：：隐藏加号
    private void hidePlusSign() {
        plusHorizontal.setVisible(false);
        plusVertical.setVisible(false);
    }

    // 文件读取：：：重建下属流程图
    public void rebuildFlowCharts(FlowChartsData flowChartsData) {
        List<String> ids = flowChartsData.getIds();
        List<String> text = flowChartsData.getText();
        List<String> splittext = null;

        // 判断是否有题库
        if (!flowChartsData.getQFlowChartIds().isEmpty()) {
            this.QflowChartsIds = flowChartsData.getQFlowChartIds();
            this.QSetsnames = flowChartsData.getQSetsNames();
            this.QSetsTexts = flowChartsData.getQSetsTexts();
            this.QSetsImagePaths = flowChartsData.getQSetsImagePaths();

            // 为各 QTypeNode 重建下属流程图
            for (int i = 0; i < ids.size(); i++) {
                splittext = Arrays.asList(text.get(i).split("\\$"));

                // 为有题库的流程图重建题库
                int finalI = i;
                if (this.QflowChartsIds.stream().filter(id -> id.equals(ids.get(finalI))).findAny().orElse(null) != null) {
                    FlowChart flowChart = new FlowChart(
                            this.parentScrollPane,
                            ids.get(i),
                            splittext,
                            this.QSetsnames.get(this.QflowChartsIds.indexOf(ids.get(i))),
                            this.QSetsTexts.get(this.QflowChartsIds.indexOf(ids.get(i))),
                            this.QSetsImagePaths.get(this.QflowChartsIds.indexOf(ids.get(i)))
                    );
                    flowCharts.add(flowChart);  //  下层流程图列表管理
                    flowChart.parentQTypeNode = this;   //  流程图认主
                    bindHeadNode(flowChart);    //  流程图连线
                    bindFlowChartPosition(flowChart, flowCharts.size() - 1);   //  流程图位置绑定在末尾
                } else {
                    FlowChart flowChart = new FlowChart(
                            this.parentScrollPane,
                            ids.get(i),
                            splittext
                    );
                    flowCharts.add(flowChart);  //  下层流程图列表管理
                    flowChart.parentQTypeNode = this;   //  流程图认主
                    bindHeadNode(flowChart);    //  流程图连线
                    bindFlowChartPosition(flowChart, flowCharts.size() - 1);   //  流程图位置绑定在末尾
                }
            }
        } else {
            // 为各 QTypeNode 重建下属流程图
            for (int i = 0; i < ids.size(); i++) {
                splittext = Arrays.asList(text.get(i).split("\\$"));

                FlowChart flowChart = new FlowChart(
                        this.parentScrollPane,
                        ids.get(i),
                        splittext
                );
                flowCharts.add(flowChart);  //  下层流程图列表管理
                flowChart.parentQTypeNode = this;   //  流程图认主
                bindHeadNode(flowChart);    //  流程图连线
                bindFlowChartPosition(flowChart, flowCharts.size() - 1);   //  流程图位置绑定在末尾
            }
        }

        if (!isFlowChartVisible && !flowCharts.isEmpty()) {
            hideAllFlowCharts();
            showPlusSign();
        }
    }
}