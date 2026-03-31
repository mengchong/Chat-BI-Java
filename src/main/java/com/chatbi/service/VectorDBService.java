package com.chatbi.service;

import com.chatbi.config.AppConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class VectorDBService {
    private List<VectorData> dataStore;

    @Autowired
    public VectorDBService(AppConfig appConfig) {
        this.dataStore = new ArrayList<>();
    }

    // 插入向量
    public void insert(VectorData data) {
        dataStore.addAll(data.getBatchData());
    }

    // 搜索相似向量
    public List<?> search(float[] queryEmbedding, int topK) {
        // 简化实现，实际实现需要计算向量相似度
        return new ArrayList<>();
    }

    // 向量数据类
    public static class VectorData {
        private List<Long> ids;
        private List<float[]> embeddings;
        private List<String> texts;

        public VectorData(List<Long> ids, List<float[]> embeddings, List<String> texts) {
            this.ids = ids;
            this.embeddings = embeddings;
            this.texts = texts;
        }

        public List<Long> getIds() {
            return ids;
        }

        public List<float[]> getEmbeddings() {
            return embeddings;
        }

        public List<String> getTexts() {
            return texts;
        }

        public List<VectorData> getBatchData() {
            List<VectorData> batch = new ArrayList<>();
            for (int i = 0; i < ids.size(); i++) {
                batch.add(new VectorData(
                        List.of(ids.get(i)),
                        List.of(embeddings.get(i)),
                        List.of(texts.get(i))
                ));
            }
            return batch;
        }
    }
}