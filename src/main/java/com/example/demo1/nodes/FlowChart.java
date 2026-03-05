package com.example.demo1.nodes;

import com.example.demo1.sets.QSetManager;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

import java.util.*;
import java.util.stream.Collectors;

public class FlowChart {

    private Rectangle headNode; // 流程图头矩形框
    private List<Rectangle> nodes; // 流程图步骤矩形框列表
    private List<Line> lines; // 步骤矩形框连接线列表
    private double spacing = 80; // 步骤矩形框中心间距
    private List<Text> labels = new ArrayList<>(); // 存储所有文本标签
    private TextInputDialog indexDialog = new TextInputDialog(); // 增删文本框编号输入对话框
    private TextInputDialog textDialog = new TextInputDialog(); // 修改文本框编号输入对话框
    protected QTypeNode parentQTypeNode; // 关联父节点

    protected Group parentGroup;  // 父容器改为 Group
    protected ScrollPane parentScrollPane; // 用于坐标转换

    // 题目集：：：存储关联内容的数据结构
    private QSetManager qsetManager;

    // 文件存储：：：题目集数据
    private String QSetsId;
    private String QSetsName;
    private String QSetsText;
    private String QSetsImagePath;

    // 数据保存与读取：：：唯一标识符（UUID）
    private String id;

    public FlowChart(ScrollPane scrollPane) {
        this.parentScrollPane = scrollPane;
        this.parentGroup = (Group) scrollPane.getContent(); // 从ScrollPane获取Group容器
        this.nodes = new ArrayList<>();
        this.lines = new ArrayList<>();
        this.id = UUID.randomUUID().toString();
        qsetManager = new QSetManager(id);

        initialize();   // 初始化流程图
        initContextMenu();  //  初始化右键菜单
    }

    // 文件读取：：：
    public FlowChart(ScrollPane scrollPane, String id, List<String> textStrings) {
        this.parentScrollPane = scrollPane;
        this.parentGroup = (Group) scrollPane.getContent(); // 从ScrollPane获取Group容器
        this.nodes = new ArrayList<>();
        this.lines = new ArrayList<>();
        this.id = id;
        qsetManager = new QSetManager(id);

        rebuildFlowChart(scrollPane, textStrings);
        initContextMenu();  //  初始化右键菜单
    }

    // 文件读取：：：重建流程图（有题库）
    public FlowChart(ScrollPane scrollPane, String id, List<String> textStrings, String QSetsName, String QSetsText, String QSetsImagePath) {
        this.parentScrollPane = scrollPane;
        this.parentGroup = (Group) scrollPane.getContent(); // 从ScrollPane获取Group容器
        this.nodes = new ArrayList<>();
        this.lines = new ArrayList<>();
        this.id = id;
        qsetManager = new QSetManager(
                id,
                Arrays.asList(QSetsName.split("\\$")),
                Arrays.asList(QSetsText.split("\\$")),
                Arrays.asList(QSetsImagePath.split("\\$"))
        );

        rebuildFlowChart(scrollPane, textStrings);
        initContextMenu();  //  初始化右键菜单
    }

    // 初始化流程图
    private void initialize() {
        // 创建头矩形框
        this.headNode = createHeadNode();
        nodes.add(headNode);
        Text headLabel = createLabel("禁止留空", headNode);
        parentGroup.getChildren().addAll(headNode, headLabel);
        labels.add(headLabel);

        // 创建后续矩形框
        for (int i = 1; i < 3; i++) { // 示例：创建 2 个矩形框
            Rectangle Stepnode = createStepNode(i);
            nodes.add(Stepnode);
            Text stepLabel = createLabel("禁止留空", Stepnode);
            parentGroup.getChildren().addAll(Stepnode, stepLabel);
            labels.add(stepLabel);

            // 创建连接线
            Line line = createLine(nodes.get(i - 1), Stepnode);
            lines.add(line);
        }
    }

    // getters and setters
    public Rectangle getHeadNode() {
        return headNode;
    }

    public void setHeadNode(Rectangle headNode) {
        this.headNode = headNode;
    }

    public String get_Id() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getQFlowChartId_2FlowChartsData() {
        setQSetsId();
        return QSetsId;
    }

    public void setQSetsId() {
        this.QSetsId = this.qsetManager.getFlowChartId();
    }

    // 文件存储：：：将流程图各文本框转换为以 $ 分隔的字符串
    public String getTexts_2FlowChartsData() {
        return String.join("$", labels.stream().map(Text::getText).collect(Collectors.toList()));
//                return labels.stream()
//                        .map(Text::getText)
//                        .filter(text -> !text.isEmpty())
//                        .collect(Collectors.joining("$"));
    }

    //
    public String getQSetsName_2FlowChartsData() {
        setQSetsName_fromQSetManager();
        return this.QSetsName;
    }

    //
    public void setQSetsName_fromQSetManager() {
        this.QSetsName = this.qsetManager.getNames_2FlowChart();
    }

    //
    public String getQSetsText_2FlowChartsData() {
        setQSetsText_fromQSetManager();
        return QSetsText;
    }

    //
    public void setQSetsText_fromQSetManager() {
        this.QSetsText = this.qsetManager.getTexts_2FlowChart();
    }

    //
    public String getQSetsImagePath_2FlowChartsData() {
        setQSetsImagePath_fromQSetManager();
        return QSetsImagePath;
    }

    //
    public void setQSetsImagePath_fromQSetManager() {
        this.QSetsImagePath = this.qsetManager.getImagePaths_2FlowChart();
    }

    // 创建头矩形框
    private Rectangle createHeadNode() {
        Rectangle rectangle = new Rectangle(120, 60); // 设置矩形的宽度和高度
        rectangle.setArcWidth(10); // 圆角宽度
        rectangle.setArcHeight(10); // 圆角高度
        rectangle.setFill(Color.WHITE); // 白色背景
        rectangle.setStroke(Color.RED); // 红色边框

        return rectangle;
    }

    // 创建步骤矩形框
    private Rectangle createStepNode(int stepNum) {
        Rectangle rectangle = new Rectangle(120, 60); // 设置矩形的宽度和高度
        rectangle.translateXProperty().bind(this.headNode.translateXProperty()); // 设置矩形的X坐标
        rectangle.translateYProperty().bind(this.headNode.translateYProperty().add(stepNum * spacing)); // 设置矩形的Y坐标
        rectangle.setArcWidth(10); // 圆角宽度
        rectangle.setArcHeight(10); // 圆角高度
        rectangle.setFill(Color.WHITE); // 白色背景
        rectangle.setStroke(Color.RED); // 红色边框

        return rectangle;
    }

    //  调整所有节点位置
    private void relayoutNodes() {
        // 解绑所有位置绑定
        for (int i = 1; i < nodes.size(); i++) {
            nodes.get(i).translateYProperty().unbind();
        }

        double h = 0;
        h += headNode.getHeight() + 10;

        // 重新绑定位置
        for (int i = 1; i < nodes.size(); i++) {
            nodes.get(i).translateYProperty().bind(
                    headNode.translateYProperty().add(h)
            );

            h += nodes.get(i).getHeight() + 10;
        }
    }

    // 创建文本框：：：处理创建逻辑
    private Text createLabel(String text, Rectangle node) {
        Text label = new Text(text);
        label.setFill(Color.RED);

        // 初始绑定位置（后续会动态调整）
        adjustLabelPosition(label, node);

        // 监听文本变化
        label.textProperty().addListener((obs, oldVal, newVal) -> {
            Platform.runLater(() -> {
                // 计算文本实际尺寸
                double textWidth = label.getLayoutBounds().getWidth();
                double textHeight = label.getLayoutBounds().getHeight();
                double padding = 10; // 内边距

                // 设置矩形新尺寸（宽=文本宽+2*边距，高=文本高+2*边距）
                node.setWidth(textWidth + 2 * padding);
                node.setHeight(textHeight + 2 * padding);

                // 重新调整标签位置
                adjustLabelPosition(label, node);

                // 调节各节点位置
                relayoutNodes();
            });
        });

        return label;
    }

    // 创建文本框：：：实现文本框自适应大小
    private void adjustLabelPosition(Text label, Rectangle node) {
        // 解绑旧的位置绑定
        label.translateXProperty().unbind();
        label.translateYProperty().unbind();

        // 绑定在节点左上角
        label.translateXProperty().bind(node.translateXProperty().add(10));
        label.translateYProperty().bind(node.translateYProperty().add(20));
    }

    // 创建文本框：：：创建步骤间连接线
    private Line createLine(Rectangle from, Rectangle to) {
        Line line = new Line();
        line.setStroke(Color.RED); // 红色直线
        line.setStrokeWidth(2);

        // 绑定线段位置
        line.startXProperty().bind(from.translateXProperty().add(from.getWidth() / 2));
        line.startYProperty().bind(from.translateYProperty().add(from.getHeight() / 2));
        line.endXProperty().bind(to.translateXProperty().add(to.getWidth() / 2));
        line.endYProperty().bind(to.translateYProperty().add(to.getHeight() / 2));

        parentGroup.getChildren().addFirst(line);
        return line;
    }

    // 初始化右键菜单
    private void initContextMenu() {
        // 修改文本节点按钮
        MenuItem rewriteText = new MenuItem("rewriteText");
        rewriteText.setOnAction(event -> handleRewriteText());

        // 创建删除按钮
        MenuItem deleteItem = new MenuItem("delete_FlowChart");
        deleteItem.setOnAction(event -> handleDelete());

        // 删除文本节点按钮
        MenuItem deleteTextNode = new MenuItem("delete_TextNode");
        deleteTextNode.setOnAction(event -> handleDeleteNode());

        // 新增文本节点按钮
        MenuItem newTextNode = new MenuItem("new_TextNode");
        newTextNode.setOnAction(event -> handleInsertNode());

        // 显示题目集
        ContextMenu contextMenu = new ContextMenu();
        // QSet扩展栏菜单项
        CustomMenuItem qsetExpandItem = new CustomMenuItem();
        MenuItem qsetHeader = new MenuItem("QSet");
        qsetHeader.setOnAction(e -> toggleQSetMenu(qsetExpandItem));

        // 扩展栏内容容器
        qsetExpandItem.setContent(qsetManager.getQSetMenuContent());
        qsetExpandItem.setHideOnClick(false);

        // 添加新建按钮
        Button newQBtn = new Button("new_Q");
        newQBtn.setOnAction(e -> createNewQSet());
        qsetManager.getQSetMenuContent().getChildren().add(0, newQBtn);

        // 绑定右键事件到头节点
        contextMenu.getItems().addAll(rewriteText, deleteTextNode, newTextNode, deleteItem, qsetHeader, qsetExpandItem);
        headNode.setOnContextMenuRequested(e -> {
            contextMenu.show(headNode, e.getScreenX(), e.getScreenY());
        });
    }

    // 全体元素隐藏与显示：：：统一设置流程图所有元素的可见性
    public void setVisible(boolean visible) {
        headNode.setVisible(visible);
        for (Rectangle node : nodes) {
            node.setVisible(visible);
        }
        for (Line line : lines) {
            line.setVisible(visible);
        }
        for (Text label : labels) {
            label.setVisible(visible);
        }
    }

    // 删除流程图：：：处理删除逻辑
    private void handleDelete() {
        // 创建确认对话框
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("删除流程图");
        confirmDialog.setHeaderText("确定要删除此流程图吗？");
        confirmDialog.setContentText("该操作将永久删除流程图及其所有关联数据！");

        // 自定义按钮文本
        ButtonType confirmButton = new ButtonType("确认删除", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("取消", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmDialog.getButtonTypes().setAll(confirmButton, cancelButton);

        // 显示对话框并处理响应
        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == confirmButton) {
                // 执行删除逻辑
                // (1) 解绑连接
                parentQTypeNode.unbindFlowChart(this);

                // (2) 删除所有元素
                parentGroup.getChildren().removeAll(nodes);
                parentGroup.getChildren().removeAll(lines);
                parentGroup.getChildren().removeAll(labels);

                // (3) 更新后续流程图位置
                parentQTypeNode.rearrangeFlowCharts();

                // (4) 清理数据引用
                nodes.clear();
                lines.clear();
                labels.clear();
            }
        });
    }

    // 流程图新增节点：：：处理新增节点逻辑（排除头节点）
    private void handleInsertNode() {
        // (1) 获取用户输入位置
        indexDialog.setHeaderText("输入插入位置（2~" + (nodes.size() + 1) + ")");
        indexDialog.showAndWait().ifPresent(indexStr -> {
            try {
                int index = Integer.parseInt(indexStr) - 1;
                if (index < 1 || index > nodes.size()) return;

                // (2) 创建新节点并插入
                Rectangle newNode = createInsertedNode(index);
                Text newLabel = createLabel("禁止留空", newNode);
                labels.add(index, newLabel);

                // (3) 调整连接和位置
                relinkAfterInsert(index, newNode);
                relayoutNodes();

                parentGroup.getChildren().addAll(newNode, newLabel);
            } catch (NumberFormatException e) { /* 忽略非法输入 */ }
        });
    }

    // 流程图新增节点：：：创建新节点
    private Rectangle createInsertedNode(int insertPos) {
        Rectangle node = new Rectangle(120, 60);
        node.setArcWidth(10);
        node.setArcHeight(10);
        node.setFill(Color.WHITE);
        node.setStroke(Color.RED);

        // 临时绑定位置（后续会重新布局）
        node.translateXProperty().bind(headNode.translateXProperty());
        node.translateYProperty().bind(headNode.translateYProperty()
                .add(insertPos * spacing));

        nodes.add(insertPos, node);
        return node;
    }

    // 流程图新增节点：：：调整新节点相关连接
    private void relinkAfterInsert(int index, Rectangle newNode) {
        // 若有原连接线断开原连接线
        if (index > 1 && index < nodes.size() - 1) {
            Line oldLine = lines.get(index - 1);
            parentGroup.getChildren().remove(oldLine);
            lines.remove(oldLine); // 移除旧线
        }

        // 新建上连接线
        Line lineBefore = createLine(nodes.get(index - 1), newNode);

        //  若有下节点建立下连接线
        if (index > 1 && index < nodes.size() - 1) {
            Line lineAfter = createLine(newNode, nodes.get(index + 1));
            lines.add(index - 1, lineAfter);
        }

        lines.add(index - 1, lineBefore);
    }

    //  流程图删除节点：：：处理删除节点逻辑（排除头节点）
    private void handleDeleteNode() {
        indexDialog.setHeaderText("输入删除位置（2~" + (nodes.size()) + ")");
        indexDialog.showAndWait().ifPresent(indexStr -> {
            try {
                int userIndex = Integer.parseInt(indexStr) - 1;
                int listIndex = userIndex; // 转换为0-based索引（头节点不在逻辑中）

                // 校验输入范围
                if (userIndex < 1 || userIndex >= nodes.size()) return;

                /*===== 安全删除连接线 =====*/
                // 删除前一条连接线（如果存在）
                if (listIndex > 0 && listIndex - 1 < lines.size()) {
                    Line prevLine = lines.get(listIndex - 1);
                    parentGroup.getChildren().remove(prevLine);
                    lines.remove(listIndex - 1);
                }

                // 删除后一条连接线（如果存在）
                if (listIndex < lines.size()) {
                    Line nextLine = lines.get(listIndex);
                    parentGroup.getChildren().remove(nextLine);
                    lines.remove(listIndex);
                }

                /*===== 重建相邻连接 =====*/
                if (listIndex > 0 && listIndex < nodes.size() - 1) {
                    Line newLine = createLine(nodes.get(listIndex - 1), nodes.get(listIndex));
                    lines.add(listIndex - 1, newLine);
                }

                /*===== 删除节点元素 =====*/
                Rectangle removedNode = nodes.get(listIndex);
                Text removedLabel = labels.get(listIndex);
                parentGroup.getChildren().removeAll(removedNode, removedLabel);
                nodes.remove(listIndex);
                labels.remove(listIndex);

                /*===== 重新绑定所有后续节点位置 =====*/
                relayoutNodes();
                updateAllLines();

            } catch (IndexOutOfBoundsException | NumberFormatException e) {
                System.err.println("删除节点时发生异常: " + e.getMessage());
            }
        });
    }

    //  流程图删除节点：：：更新所有连接线
    private void updateAllLines() {
        // 移除旧连接线
        parentGroup.getChildren().removeAll(lines);
        lines.clear();

        // 重建所有连接线
        for (int i = 1; i < nodes.size(); i++) {
            Line line = createLine(nodes.get(i - 1), nodes.get(i));
            lines.add(line);
        }
    }

    // 修改节点文本：：：处理修改文本逻辑
    private void handleRewriteText() {
        // (1) 获取用户输入位置
        indexDialog.setHeaderText("输入要修改的节点位置（1~" + (nodes.size()) + ")"); //   包括头节点
        indexDialog.showAndWait().ifPresent(indexStr -> {
            try {
                int userIndex = Integer.parseInt(indexStr);
                if (userIndex < 1 || userIndex > nodes.size()) return;
                int listIndex = userIndex - 1;

                // 创建自定义多行输入对话框
                Dialog<String> dialog = new Dialog<>();
                dialog.setTitle("修改文本");
                dialog.setHeaderText("输入新的文本: ");

                // 创建确认按钮
                ButtonType confirmButton = new ButtonType("确认", ButtonBar.ButtonData.OK_DONE);
                dialog.getDialogPane().getButtonTypes().addAll(confirmButton, ButtonType.CANCEL);

                // 创建文本框区域并设置初始文本
                TextArea textArea = new TextArea(labels.get(listIndex).getText());
                textArea.setWrapText(true);
                textArea.setPrefRowCount(12); //  默认显示行数
                textArea.setPrefColumnCount(6);

                // 处理回车键事件
                textArea.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                    if (event.getCode() == KeyCode.ENTER && !event.isShiftDown()) {
                        event.consume();
                        textArea.insertText(textArea.getCaretPosition(), "\n");
                    }
                });

                dialog.getDialogPane().setContent(textArea);
                dialog.setResultConverter(buttonType ->
                        buttonType == confirmButton ? textArea.getText() : null
                );

                // 更新标签文本
                dialog.showAndWait().ifPresent(newText -> {
                    labels.get(listIndex).setText(newText);
                    // 确保文本自动换行显示
                    labels.get(listIndex).setWrappingWidth(nodes.get(listIndex).getWidth() - 20);
                });

            } catch (IndexOutOfBoundsException | NumberFormatException e) {
                showAlert("输入错误", "请输入有效的节点位置");
            }
        });
    }

    // 修改节点文本：：：显示错误提示
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // 题目集隐藏与显示
    private void toggleQSetMenu(CustomMenuItem item) {
        item.setVisible(!item.isVisible());
    }

    // 新建题目
    private void createNewQSet() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("新建题目集");
        dialog.setHeaderText("输入题目集名称（Shift+Enter换行）");

        ButtonType confirmButton = new ButtonType("确认", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmButton, ButtonType.CANCEL);

        TextArea textArea = new TextArea("QSet");
        textArea.setWrapText(true);
        textArea.setPrefRowCount(2);

        textArea.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER && !event.isShiftDown()) {
                event.consume();
                textArea.insertText(textArea.getCaretPosition(), "\n");
            }
        });

        dialog.getDialogPane().setContent(textArea);
        dialog.setResultConverter(buttonType ->
                buttonType == confirmButton ? textArea.getText() : null
        );

        dialog.showAndWait().ifPresent(name ->
                qsetManager.createNewQSet(name.replace("\n", " ")) // 换行符处理
        );
    }

    // 创建自适应标签（集成handleRewriteText逻辑）
    private Text createAdaptiveLabel(String text, Rectangle node) {
        Text label = new Text(text);
        label.setFill(Color.RED);
        label.setWrappingWidth(node.getWidth() - 20); // 初始换行宽度

        // 文本变化监听器（复用handleRewriteText核心逻辑）
        label.textProperty().addListener((obs, oldVal, newVal) -> {
            Platform.runLater(() -> {
                // 计算动态尺寸
                double padding = 10;
                double textWidth = Math.max(label.getLayoutBounds().getWidth(), 80);
                double textHeight = label.getLayoutBounds().getHeight();

                // 更新节点尺寸
                node.setWidth(textWidth + 2 * padding);
                node.setHeight(textHeight + 2 * padding);

                // 保持文本换行同步
                label.setWrappingWidth(node.getWidth() - 20);

                // 触发全局重布局
                relayoutNodes();
                updateAllLines();
            });
        });

        // 初始尺寸设置
        adjustLabelSize(label, node);
        adjustLabelPosition(label, node);

        return label;
    }

    // 标签尺寸初始调整
    private void adjustLabelSize(Text label, Rectangle node) {
        double padding = 10;
        double textWidth = Math.max(label.getLayoutBounds().getWidth(), 80);
        double textHeight = label.getLayoutBounds().getHeight();

        node.setWidth(textWidth + 2 * padding);
        node.setHeight(textHeight + 2 * padding);
        label.setWrappingWidth(node.getWidth() - 20);
    }

    // 动态节点创建（带初始尺寸绑定）
    private Rectangle createDynamicNode(int index) {
        Rectangle node = new Rectangle(120, 60);
        node.setArcWidth(10);
        node.setArcHeight(10);
        node.setFill(Color.WHITE);
        node.setStroke(Color.RED);

        // 动态位置绑定
        node.translateXProperty().bind(headNode.translateXProperty());

        // 初始尺寸基于头节点
        node.setWidth(headNode.getWidth());
        node.setHeight(headNode.getHeight());

        return node;
    }

    // 文件读取：：：重建流程图图形
    public void rebuildFlowChart(ScrollPane scrollpane, List<String> textStrings) {
        // 创建头节点（带自适应处理）
        this.headNode = createHeadNode();
        nodes.add(headNode);
        Text headLabel = createAdaptiveLabel(textStrings.getFirst(), headNode);
        parentGroup.getChildren().addAll(headNode, headLabel);
        labels.add(headLabel);

        // 创建后续矩形框
        for (int i = 1; i < textStrings.size(); i++) {
            Rectangle stepNode = createDynamicNode(i);
            Text stepLabel = createAdaptiveLabel(textStrings.get(i), stepNode);

            parentGroup.getChildren().addAll(stepNode, stepLabel);
            labels.add(stepLabel);
            nodes.add(stepNode);

            // 创建连接线
            Line line = createLine(nodes.get(i - 1), stepNode);
            lines.add(line);
        }

        // 初始布局调整
        Platform.runLater(() -> {
            relayoutNodes();
            updateAllLines();
        });
    }
}