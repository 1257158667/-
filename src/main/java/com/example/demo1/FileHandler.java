package com.example.demo1;

import com.example.demo1.datas.FlowChartsData;
import com.example.demo1.datas.NodeData;
import com.example.demo1.nodes.Node;
import com.example.demo1.nodes.QTypeNode;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class FileHandler {
    // 保存到文件：：：项目根目录下的 save 文件夹
    private static final String SAVE_DIR = System.getProperty("user.dir") + File.separator + "save";

    private static final Gson GSON = new GsonBuilder()
            .excludeFieldsWithoutExposeAnnotation()
            .create();

    // 保存到文件
    public static void saveToFile(List<Node> nodes, String filePath) {
        // 确保保存目录存在
        File saveDir = new File(SAVE_DIR);
        if (!saveDir.exists()) saveDir.mkdirs();

        // 序列化并保存节点结构
        List<NodeData> nodeDataList = nodes.stream()
                .map(node -> {
                    NodeData data = new NodeData(
                            node.get_ID(),
                            node.getLabel().getText(),
                            node.getClass().getSimpleName(),
                            node.getTranslateX(),
                            node.getTranslateY(),
                            node.getUpponNodesID_2NodeData(),
                            node.getDownNodesID_2NodeData(),
                            node.getIsDownNodeVisible()
                    );

                    // 如果是 QTypeNode，保存下属流程图数据
                    if (node.getClass().getSimpleName().equals("QTypeNode")) {
                        QTypeNode qTypeNode = (QTypeNode) node;
                        FlowChartsData flowChartsData = new FlowChartsData(((QTypeNode) node).getFlowCharts());
                        data.setFlowChartsIds(flowChartsData.get_Ids_2NodeData());
                        data.setFlowChartsText_fromFlowChartsData(flowChartsData.getText_2NodeData());
                        data.setIsFlowChartVisible(((QTypeNode) node).getIsFlowChartVisible());

                        // 若有下属题库，保存下属题库
                        data.setQflowChartsIds(flowChartsData.getQFlowChartIds_2NodeData());
                        data.setQSetsNames(flowChartsData.getQSetsNames_2NodeData());
                        data.setQSetsTexts(flowChartsData.getQSetsTexts_2NodeData());
                        data.setQSetsImagePaths(flowChartsData.getQSetsImagePaths_2NodeData());
                    }
                    return data;
                })
                .collect(Collectors.toList());

        try (FileWriter writer = new FileWriter(filePath)) {
            GSON.toJson(nodeDataList, writer);
        } catch (IOException e) {
            System.err.println("保存失败: " + e.getMessage());
        }
    }

    // 从文件读取
    public static List<NodeData> loadFromFile(String filePath) {
        try (FileReader reader = new FileReader(filePath)) {
            return GSON.fromJson(reader, new TypeToken<List<NodeData>>() {
            }.getType());
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
