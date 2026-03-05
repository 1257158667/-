package com.example.demo1.nodes;

import com.example.demo1.datas.FlowChartsData;
import com.example.demo1.datas.NodeData;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

import java.util.*;

public abstract class Node extends Rectangle {
    protected double initialX, initialY;   // 记录鼠标按下时的初始位置
    public Text label;                  // 节点文本
    protected ContextMenu contextMenu;     // 右键菜单
    protected List<Node> downNodes = new ArrayList<>(); // 下层节点
    protected List<Node> uponNodes = new ArrayList<>(); // 上层节点
    protected static final double PADDING_HORIZONTAL = 10; // 左右内边距
    protected static final double PADDING_VERTICAL = 15;   // 上下内边距
    protected boolean isDownNodeVisible = true; // 默认显示下层节点

    protected Group parentGroup;  // 父容器改为Group
    protected ScrollPane parentScrollPane; // 用于坐标转换

    // 用于存储子节点的相对偏移量
    protected Map<Node, Point2D> childOffsets;
    protected double relativeX; // 相对于父节点的X偏移
    protected double relativeY; // 相对于父节点的Y偏移
    private Node parent;

    // 用于存储当前与上层节点相连的线段列表
    protected List<Line> arrowLines = new ArrayList<>();

    // 用于存储当前与上层节点相连的箭头列表
    protected List<Polygon> arrowPolygons = new ArrayList<>();

    // 数据保存与读取：：：唯一标识符（UUID）
    private final String id;

    // 构造函数
    public Node(ScrollPane scrollPane, String TextName) { // 改为接收ScrollPane
        super(50, 50);
        this.id = UUID.randomUUID().toString();
        this.parentScrollPane = scrollPane;
        this.parentGroup = (Group) scrollPane.getContent(); // 从ScrollPane获取Group容器
        this.childOffsets = new HashMap<>();

        initializeNode(TextName);
    }

    // 文本框初始化
    private void initializeNode(String TextName) {
        // 初始化样式和功能（原有代码移至此处）
        setFill(Color.WHITE);
        setStroke(Color.BLACK);
        setStrokeWidth(2);

        // 初始化文本
        label = new Text(TextName);
        label.setFill(Color.BLACK);


        parentGroup.getChildren().addAll(this, label); // 添加到Group容器

        updateNodeSize();
        enableDrag();
        createContextMenu();

        // 绑定右键菜单到当前节点
        setOnContextMenuRequested(event ->
                contextMenu.show(this, event.getScreenX(), event.getScreenY()));
    }

    // getters and setters
    public void setParent(Node parent) {
        this.parent = parent;
    }

    // 获取父节点
//            public Node getParent() {
//                return parent;
//            }

    public List<Node> getUponNodes() {
        return uponNodes; // 返回拷贝以防止外部修改
    }

    public List<Node> getDownNodes() {
        return downNodes;  // 返回拷贝以防止外部修改
    }

    public Text getLabel() {
        return label;
    }

    public String get_ID() {
        return id;
    }

    public boolean getIsDownNodeVisible() {
        return isDownNodeVisible;
    }

    public void setIsDownNodeVisible(boolean downNodeVisible) {
        isDownNodeVisible = downNodeVisible;
    }

    //
    public String getUpponNodesID_2NodeData() {
        StringBuilder output = new StringBuilder();
        while (!uponNodes.isEmpty()) {
            output.append(uponNodes.getFirst().get_ID()).append(",");
            uponNodes.removeFirst();
        }
        return output.toString();
    }

    //
    public String getDownNodesID_2NodeData() {
        StringBuilder output = new StringBuilder();
        while (!downNodes.isEmpty()) {
            output.append(downNodes.getFirst().get_ID()).append(",");
            downNodes.removeFirst();
        }
        return output.toString();
    }

    // 检查两个节点是否存在直接连接
    protected boolean checkConnection(Node a, Node b) {
        return a.getUponNodes().contains(b) || a.getDownNodes().contains(b);
    }

    // 启用拖拽功能
    private void enableDrag() {
        setOnMousePressed(event -> {
            // 计算缩放后的实际坐标
            double scale = parentGroup.getLocalToSceneTransform().getMxx();
            initialX = (event.getSceneX() / scale) - getTranslateX();
            initialY = (event.getSceneY() / scale) - getTranslateY();

            // 计算下层所有节点相对坐标（当节点隐藏下层节点时）
            if (!isDownNodeVisible) {
                // 隐藏时递归记录所有下层节点的偏移量
                recordChildOffsets();
            } else {
                // 显示时清除偏移记录
                childOffsets.clear();
            }

            event.consume(); // 阻止事件冒泡
        });

        setOnMouseDragged(event -> {
            double scale = parentGroup.getLocalToSceneTransform().getMxx();
            double offsetX = (event.getSceneX() / scale) - initialX;
            double offsetY = (event.getSceneY() / scale) - initialY;

            setTranslateX(offsetX);
            setTranslateY(offsetY);
            label.setTranslateX(offsetX);
            label.setTranslateY(offsetY);

            // 递归更新所有下层节点位置（包括隐藏的）
            setChildOffset(offsetX, offsetY);

            updateArrows(); // 更新箭头位置
            updateLabelPosition(); // 更新文本位置
            event.consume(); // 阻止事件冒泡
        });
    }

    // 新增：考虑缩放的文本居中方法
    private void updateLabelPosition() {
        label.setX(10);
        label.setY(20);
    }

    // 添加下层节点
    public void addDownNode(Node node) {
        downNodes.add(node);
    }

    // 设置上层节点
    public void addUponNode(Node node) {
        uponNodes.add(node);
    }

    // 创建右键菜单
    private void createContextMenu() {
        contextMenu = new ContextMenu();

        // 重写节点文本
        MenuItem rewriteNode = new MenuItem("Rewrite Node");
        rewriteNode.setOnAction(event -> {
            rewriteNode();
        });

        // 新建上层节点连接
        MenuItem newUponNode = new MenuItem("New Upon Node");
        newUponNode.setOnAction(event -> {
            newUponNode();
        });

        // 下层节点隐藏与显示
        MenuItem changeStructure = new MenuItem("Change Structure");
        changeStructure.setOnAction(event -> {
            toggleDownNodesVisibility();
        });

        // 添加菜单显示前的事件监听下层节点是否可隐藏
        contextMenu.setOnShowing(event -> {
            changeStructure.setDisable(!checkCanHideDownNodes());
        });

        // 删除连接
        MenuItem deleteLink = new MenuItem("Delete Link");
        deleteLink.setOnAction(event -> {
            handleDeleteLink();
        });

        // 删除节点
        MenuItem deleteNodeItem = new MenuItem("delete_Node");
        deleteNodeItem.setOnAction(event -> handleDeleteNode());

        // 创建知识点节点
        MenuItem newKnowledgeItem = new MenuItem("newKnowledgeNode");
        newKnowledgeItem.setStyle("-fx-background-color: transparent;");
        newKnowledgeItem.setOnAction(event -> {
            // 在当前节点位置创建新KnowledgeNode
            new KnowledgeNode(parentScrollPane, this.getTranslateX(), this.getTranslateY());
        });

        // 创建题型节点
        MenuItem newQTypeItem = new MenuItem("newQTypeNode");
        newQTypeItem.setStyle("-fx-background-color: transparent;");
        newQTypeItem.setOnAction(event -> {
            // 在当前节点位置创建新QTypeNode
            new QTypeNode(parentScrollPane, this.getTranslateX(), this.getTranslateY());
        });

        contextMenu.getItems().addAll(
                rewriteNode,
                newUponNode,
                changeStructure,
                deleteLink,
                deleteNodeItem,
                newKnowledgeItem,
                newQTypeItem
        );
    }

    // 删除连接：：：删除节点连接
    protected void handleDeleteLink() {
        setFill(Color.PURPLE); // 背景变紫
        parentGroup.setOnMouseClicked(event -> {
            if (event.getTarget() instanceof Node targetNode) {
                if (targetNode != this) {
                    if (checkConnection(this, targetNode)) {
                        removeConnection(this, targetNode);
                        removeConnection(targetNode, this);
                    }
                    parentGroup.setOnMouseClicked(null); // 移除监听
                } else {
                    parentGroup.setOnMouseClicked(null); // 移除监听
                }
                setFill(Color.WHITE); // 恢复背景颜色
            }
        });
    }

    // 删除连接：：：删除连接线段及图形
    protected void removeConnection(Node from, Node to) {
        // 先解除线段绑定
        from.removeOldLines();
        to.removeOldLines();

        // 从列表中移除
        from.uponNodes.remove(to);
        from.downNodes.remove(to);
        to.uponNodes.remove(from);
        to.downNodes.remove(from);


        // 重新绘制箭头和线段（可选）
        from.updateArrows();
        to.updateArrows();
        from.updateLine();
        to.updateLine();
    }

    // 下层节点隐藏与显示：：：更新节点样式方法（抽象方法）
    protected abstract void updateStyle();

    // 下层节点隐藏与显示：：：节点所有元素隐藏与显示
    protected abstract void setAllVisible(boolean visible);

    // 下层节点隐藏与显示：：：切换节点可见性（向下层节点递归）
    public void toggleArrowsVisibility(boolean visible) {
        // 切换当前节点的箭头
        for (Line line : arrowLines) {
            line.setVisible(visible);
        }
        for (Polygon arrow : arrowPolygons) {
            arrow.setVisible(visible);
        }

        // 递归切换下层节点的可见性
        if (downNodes != null) {
            for (Node downNode : downNodes) {
                if (isDownNodeVisible) {
                    downNode.toggleArrowsVisibility(visible);
                    downNode.setAllVisible(visible);
                }
            }
        }
    }

    // 下层节点隐藏与显示：：：切换下层节点可见性
    private void toggleDownNodesVisibility() {
        isDownNodeVisible = !isDownNodeVisible;
        updateStyle();

        for (Node node : downNodes) {
            node.setAllVisible(isDownNodeVisible);
            node.getLabel().setVisible(isDownNodeVisible);
            node.toggleArrowsVisibility(isDownNodeVisible); // 新增调用
        }
    }

    // 下层节点隐藏与显示：：：判断下层节点是否可隐藏（任一下层节点的的所有上层节点是否与该节点相连）
    private boolean checkCanHideDownNodes() {
        for (Node downNode : downNodes) {
            for (Node upNode : downNode.getUponNodes()) {
                if (upNode != this && !isConnected(this, upNode)) {
                    return false;
                }
            }
        }
        return true;
    }

    // 下层节点隐藏与显示：：：判断下层节点是否可隐藏辅助方法（检查两个节点是否直接相连）
    private boolean isConnected(Node a, Node b) {
        return a.getUponNodes().contains(b) || b.getUponNodes().contains(a);
    }

    // 下层节点隐藏时移动：：：递归记录子节点偏移量
    private void recordChildOffsets() {
        if (!downNodes.isEmpty()) {
            for (Node child : downNodes) {
                double offsetX = child.getTranslateX() - this.getTranslateX();
                double offsetY = child.getTranslateY() - this.getTranslateY();
                childOffsets.put(child, new Point2D(offsetX, offsetY));
                child.recordChildOffsets(); // 递归处理子节点的子节点
            }
        }
    }

    // 下层节点隐藏时移动：：：递归重置子节点位置
    private void setChildOffset(double offsetX, double offsetY) {
        if (!childOffsets.isEmpty()) {
            for (Map.Entry<Node, Point2D> entry : childOffsets.entrySet()) {
                Node child = entry.getKey();
                Point2D offset = entry.getValue();

                child.setTranslateX(offsetX + offset.getX());
                child.setTranslateY(offsetY + offset.getY());
                child.getLabel().setTranslateX(offsetX + offset.getX());
                child.getLabel().setTranslateY(offsetY + offset.getY());

                // 更新连接线
                child.updateArrows();
                child.updateLine();

                child.setChildOffset(offsetX + offset.getX(), offsetY + offset.getY());
            }
        }
    }

    // 文本框设置：：：根据文本内容调整节点大小
    protected void updateNodeSize() {
        // 计算文本实际需要的空间
        double textWidth = Math.max(label.getLayoutBounds().getWidth(), 40);  // 最小宽度40
        double textHeight = Math.max(label.getLayoutBounds().getHeight(), 20); // 最小高度20

        // 设置新的节点尺寸（包含内边距）
        setWidth(textWidth + PADDING_HORIZONTAL * 2);
        setHeight(textHeight + PADDING_VERTICAL * 2);

        // 保持文本居左上角
        label.setX(10);
        label.setY(20);

        //更新与该节点相连的所有节点绑定的线段
        updateLine();

        //更新所有与当前节点相关的箭头
        updateArrows();
    }

    // 文本框设置：：：重写节点文本
    private void rewriteNode() {
        // 创建自定义对话框
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("重写节点文本");
        dialog.setHeaderText("输入新的节点文本:");

        // 设置对话框固定大小
        dialog.setResizable(false);

        // 创建确认按钮
        ButtonType confirmButton = new ButtonType("确定", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmButton, ButtonType.CANCEL);

        // 创建TextArea并启用换行
        TextArea textArea = new TextArea(label.getText());
        textArea.setWrapText(true);
        textArea.setPrefRowCount(5); // 初始显示5行
        textArea.setPrefColumnCount(40); // 设置列数，控制宽度

        /*// 绑定回车键到换行（Shift+Enter确认）
        textArea.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER && !event.isShiftDown()) {
                event.consume(); // 阻止默认行为
                // 手动插入换行符
                textArea.insertText(textArea.getCaretPosition(), "\n");
            }
        });*/

        // 创建滚动面板并设置固定大小
        ScrollPane scrollPane = new ScrollPane(textArea);
        scrollPane.setPrefViewportHeight(200); // 设置可视区域高度
        scrollPane.setPrefViewportWidth(400);  // 设置可视区域宽度
        scrollPane.setFitToWidth(true);        // 内容宽度适应滚动面板宽度
        scrollPane.setFitToHeight(false);      // 内容高度不固定，可以滚动

        // 设置滚动条策略
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        // 设置滚动面板样式
        scrollPane.setStyle("-fx-background-color: transparent;");
        scrollPane.setPadding(new Insets(5));

        // 将滚动面板添加到对话框
        VBox dialogContent = new VBox(10);
        dialogContent.setPadding(new Insets(10));
        dialogContent.getChildren().addAll(new Label("编辑文本:"), scrollPane);

        dialog.getDialogPane().setContent(dialogContent);

        // 设置对话框尺寸
        dialog.getDialogPane().setPrefSize(450, 300);

        // 设置结果转换器
        dialog.setResultConverter(buttonType -> {
            if (buttonType == confirmButton) {
                return textArea.getText();
            }
            return null;
        });

        // 显示对话框并处理结果
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newText -> {
            // 更新标签文本，并保持换行显示
            label.setText(newText);
        });
    }

    // 连接线绘制：：：新建上层节点连接
    private void newUponNode() {
        setFill(Color.BLUE); // 背景变蓝

        parentGroup.setOnMouseClicked(event -> {
            if (event.getTarget() instanceof Node targetNode) {
                if (targetNode != this) {
                    if (!checkConnection(this, targetNode)) {
                        addUponNode(targetNode);
                        targetNode.addDownNode(this);
                        drawArrowLine(targetNode, this);
                        setFill(Color.WHITE); // 恢复背景颜色
                    }
                    parentGroup.setOnMouseClicked(null); // 退出功能
                } else {
                    parentGroup.setOnMouseClicked(null); // 退出功能
                }
                setFill(Color.WHITE); // 恢复背景颜色
            }
        });
    }

    // 连接线绘制：：：更新所有与当前节点相关的线段
    private void updateLine() {
        // 更新与上层节点相连的线段
        removeOldLines();  //删除所有与上层节点相连的线段
        if (uponNodes != null) {
            for (Node node : uponNodes) {
                bindLine(node, this);  // 绘制箭头
            }
        }

        // 更新与下层节点相连的线段
        if (downNodes != null) {
            for (Node node : downNodes) {
                node.updateLine_AsDownNode(this);  // 绘制箭头
            }
        }
    }

    // 连接线绘制：：：更新所有与当前节点相关的线段辅助方法
    private void updateLine_AsDownNode(Node upon) {
        // 更新与上层节点相连的线段
        removeOldLines();  //删除所有与上层节点相连的线段
        if (uponNodes != null) {
            for (Node node : uponNodes) {
                bindLine(node, this);  // 绑定线段
            }
        }
    }

    // 连接线绘制：：：更新所有与当前节点相关的箭头
    private void updateArrows() {
        // 更新与上层节点相连的箭头
        removeOldArrows();  //删除所有与上层节点相连的箭头
        if (uponNodes != null) {
            for (Node node : uponNodes) {
                drawArrow(node, this);  // 绘制箭头
            }
        }

        // 更新与下层节点相连的箭头
        if (downNodes != null) {
            for (Node node : downNodes) {
                node.updateArrow_AsDownNode(this);  // 绘制箭头
            }
        }
    }

    // 连接线绘制：：：更新所有与当前节点相关的箭头辅助方法
    private void updateArrow_AsDownNode(Node upon) {
        // 更新与上层节点相连的箭头
        removeOldArrows();  //删除所有与上层节点相连的箭头
        if (uponNodes != null) {
            for (Node node : uponNodes) {
                drawArrow(node, this);  // 绘制箭头
            }
        }
    }

    // 连接线绘制：：：绘制带箭头线段
    public void drawArrowLine(Node from, Node to) {
        // 绑定线段
        bindLine(from, to);

        // 绘制箭头
        drawArrow(from, to);
    }

    // 连接线绘制：：：绑定线段
    private void bindLine(Node from, Node to) {
        Line arrowLine = new Line();
        arrowLine.setStroke(Color.BLACK);
        arrowLine.setStrokeWidth(2);

        // 绑定线段位置
        arrowLine.startXProperty().bind(from.translateXProperty().add(from.getWidth() / 2));
        arrowLine.startYProperty().bind(from.translateYProperty().add(from.getHeight() / 2));
        arrowLine.endXProperty().bind(to.translateXProperty().add(to.getWidth() / 2));
        arrowLine.endYProperty().bind(to.translateYProperty().add(to.getHeight() / 2));

        // 线段添加到最下图层
        parentGroup.getChildren().addFirst(arrowLine);

        // 保存线段
        arrowLines.add(arrowLine);
    }

    // 连接线绘制：：：绘制箭头
    private void drawArrow(Node from, Node to) {
        double startX = (from.translateXProperty().get() + (from.getWidth() / 2));
        double startY = (from.translateYProperty().get() + (from.getHeight() / 2));
        double endX = (to.translateXProperty().get() + (to.getWidth() / 2));
        double endY = (to.translateYProperty().get() + (to.getHeight() / 2));

        // 计算箭头角度
        double angle = Math.atan2(endY - startY, endX - startX);

        // 创建箭头（一个简单的三角形）
        double arrowLength = 15;  // 箭头的长度
        double arrowWidth = 10;   // 箭头的宽度

        // 创建箭头的三个点
        Polygon arrow = new Polygon();
        arrow.getPoints().addAll(
                (startX + endX) / 2, (startY + endY) / 2,  // 箭头顶部
                (startX + endX) / 2 - arrowLength * Math.cos(angle - Math.PI / 6), (startY + endY) / 2 - arrowLength * Math.sin(angle - Math.PI / 6),  // 箭头左侧
                (startX + endX) / 2 - arrowLength * Math.cos(angle + Math.PI / 6), (startY + endY) / 2 - arrowLength * Math.sin(angle + Math.PI / 6)   // 箭头右侧
        );
        arrow.setFill(Color.BLACK);  // 设置箭头的颜色

        // 将箭头三角形添加到图层
        parentGroup.getChildren().addFirst(arrow);

        // 保存箭头三角形
        arrowPolygons.add(arrow);
    }

    // 连接线绘制：：：删除旧的箭头
    private void removeOldArrows() {
        for (Polygon arrow : arrowPolygons) {
            parentGroup.getChildren().remove(arrow);
        }
        arrowPolygons.clear(); // 清空箭头三角形列表
    }

    // 连接线绘制：：：解绑旧线段
    private void removeOldLines() {
        for (Line arrowLine : arrowLines) {
            parentGroup.getChildren().remove(arrowLine);
        }
        arrowLines.clear(); // 清空箭头三角形列表
    }

    // 删除节点：：：处理删除节点的逻辑
    private void handleDeleteNode() {
        // 创建确认对话框
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("删除节点");
        confirmDialog.setHeaderText("确定要删除此节点吗？");
        confirmDialog.setContentText("该操作将永久删除节点及其所有关联数据！");

        // 自定义按钮文本
        ButtonType confirmButton = new ButtonType("确认删除", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("取消", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmDialog.getButtonTypes().setAll(confirmButton, cancelButton);

        // 显示对话框并处理响应
        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == confirmButton) {
                // 执行删除逻辑
                // 清理父节点中关于本节点的偏移记录
                for (Node uponNode : uponNodes) {
                    uponNode.childOffsets.remove(this);
                }

                // 从上层节点的下层列表中移除当前节点及清除连接元素
                for (Node uponNode : new ArrayList<>(uponNodes)) {
                    removeConnection(uponNode, this);
                }

                // 从下层节点的上层列表中移除当前节点及清除连接元素
                for (Node downNode : new ArrayList<>(downNodes)) {
                    removeConnection(this, downNode);
                }

                // 删除所有节点图形元素
                parentGroup.getChildren().remove(this);       // 移除节点本身
                parentGroup.getChildren().remove(label);      // 移除文本标签

                // 清除所有引用
                uponNodes.clear();
                downNodes.clear();
            }
        });
    }

    // 文件读取：：：反序列化方法：根据 NodeData 动态创建子类实例
    public static Node deserialize(ScrollPane scrollPane, NodeData data) {
        Node node = null;
        switch (data.getType()) {
            case "KnowledgeNode":
                node = new KnowledgeNode(scrollPane);
                break;
            case "QTypeNode":
                QTypeNode qTypeNode = new QTypeNode(scrollPane);
                qTypeNode.setIsFlowChartVisible(data.getIsFlowChartVisible());

                // 若有下属流程图则重建
                if (!data.getFlowChartsIds().isEmpty()) {
                    FlowChartsData flowChartsData = new FlowChartsData(
                            data.getFlowChartsIds(),
                            data.getFlowChartsText(),
                            data.getQflowChartsIds(),
                            data.getQSetsNames(),
                            data.getQSetsTexts(),
                            data.getQSetsImagePaths()
                    );
                    qTypeNode.rebuildFlowCharts(flowChartsData);
                }
                node = qTypeNode;
                break;
            default:
                throw new IllegalArgumentException("Unknown node type: " + data.getType());
        }

        // 设置基础属性
        node.setId(data.getId()); // 假设Node类有setId方法
        node.setIsDownNodeVisible(data.getIsDownNodeVisible());
        node.setTranslateX(data.getX());
        node.setTranslateY(data.getY());
        node.label.setTranslateX(data.getX());
        node.label.setTranslateY(data.getY());
        node.label.setText(data.getName());

        // 下层节点可见性状态
        if (!data.getIsDownNodeVisible()) {
            node.updateStyle();
        }

        return node;
    }

    // 文件读取：：：重建节点上下层关系及可见性
    public void rebuildConnections(Map<String, Node> nodeMap, NodeData data) {
        // 重建上层关系
        data.getUponNodeIds().stream()
                .map(nodeMap::get)
                .filter(Objects::nonNull)
                .filter(uponNode -> !this.getUponNodes().contains(uponNode))
                .forEach(uponNode -> {
                    this.addUponNode(uponNode);
                    this.drawArrowLine(uponNode, this);

                    // 重建可见性
                    if (!uponNode.getIsDownNodeVisible() || !uponNode.isVisible()) {
                        for (Line line : arrowLines) {
                            line.setVisible(false);
                        }
                        for (Polygon arrow : arrowPolygons) {
                            arrow.setVisible(false);
                        }

                        this.setAllVisible(false);

                        // 递归切换下层节点的可见性
                        if (downNodes != null) {
                            for (Node downNode : downNodes) {
                                downNode.toggleArrowsVisibility(false);
                                downNode.setAllVisible(false);
                            }
                        }
                    }
                });

        // 重建下层关系
        data.getDownNodeIds().stream()
                .map(nodeMap::get)
                .filter(Objects::nonNull)
                .filter(downNode -> !this.getDownNodes().contains(downNode))
                .forEach(this::addDownNode);
    }
}