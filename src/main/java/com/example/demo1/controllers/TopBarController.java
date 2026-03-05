package com.example.demo1.controllers;

import com.example.demo1.FileHandler;
import com.example.demo1.datas.NodeData;
import com.example.demo1.nodes.KnowledgeNode;
import com.example.demo1.nodes.Node;
import com.example.demo1.nodes.QTypeNode;

import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.ScrollPane;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

public class TopBarController {

    private Group mainContent;
    private ScrollPane scrollPane;

    // 设置主面板
    public void setMainContent(Group contentGroup, ScrollPane scrollPane) {
        this.mainContent = contentGroup;
        this.scrollPane = scrollPane;
    }

    // 新建知识点节点
    @FXML
    public void handleNewKnowledgeNode() {
        KnowledgeNode node = new KnowledgeNode(scrollPane); // 传递scrollPane作为父容器
    }

    // 新建题型节点
    @FXML
    public void handleNewQTypeNode() {
        QTypeNode node = new QTypeNode(scrollPane); // 传递scrollPane作为父容器
    }

    // 保存功能
    @FXML
    private void handleSave() {
        List<Node> nodes = mainContent.getChildren().stream()
                .filter(n -> n instanceof Node)
                .map(n -> (Node) n)
                .collect(Collectors.toList());

        // 创建文件选择器
        FileChooser fileChooser = new FileChooser();

        // 设置初始路径
        File saveDir = new File(System.getProperty("user.dir") + File.separator + "save");
        if (!saveDir.exists()) saveDir.mkdirs();
        fileChooser.setInitialDirectory(saveDir);

        // 设置默认文件名
        fileChooser.setInitialFileName("knowledge_graph.json");

        // 设置文件过滤器
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON Files", "*.json")
        );

        File file = fileChooser.showSaveDialog(scrollPane.getScene().getWindow());

        if (file != null) {
            FileHandler.saveToFile(nodes, file.getAbsolutePath());
            mainContent.getChildren().clear();
        }

    }

    // 加载功能
    @FXML
    private void handleLoad() {
        FileChooser fileChooser = new FileChooser();

        // 设置初始路径为项目根目录下的 save 文件夹
        File projectDir = new File(System.getProperty("user.dir"));
        File saveDir = new File(projectDir, "save");
        if (!saveDir.exists()) saveDir.mkdirs();
        fileChooser.setInitialDirectory(saveDir);

        fileChooser.setTitle("Load Knowledge Graph");

        // 设置文件过滤器
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON Files", "*.json")
        );
        File file = fileChooser.showOpenDialog(scrollPane.getScene().getWindow());

        if (file != null) {
            List<NodeData> nodeDataList = FileHandler.loadFromFile(file.getAbsolutePath());
            if (nodeDataList == null) return;

            // 清空当前页面
            mainContent.getChildren().clear();
            Map<String, Node> nodeMap = new HashMap<>();

            // 创建所有节点
            nodeDataList.forEach(data -> {
                Node node = Node.deserialize(scrollPane, data);
                nodeMap.put(data.getId(), node);
            });

            // 重建连接关系及可见性
            nodeDataList.forEach(data -> {
                Node currentNode = nodeMap.get(data.getId());
                if (currentNode != null) {
                    currentNode.rebuildConnections(nodeMap, data);
                }
            });
        }
    }
}