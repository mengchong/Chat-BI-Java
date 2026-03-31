package com.chatbi.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class FeedbackService {
    // 存储用户反馈
    private Map<String, Feedback> feedbackMap;
    // 存储黄金数据集（问题-SQL对）
    private List<GoldenData> goldenDataSet;

    public FeedbackService() {
        this.feedbackMap = new java.util.HashMap<>();
        this.goldenDataSet = new java.util.ArrayList<>();
    }

    // 记录用户反馈
    public void recordFeedback(String queryId, int rating, String comment, String correctedSQL) {
        Feedback feedback = new Feedback(queryId, rating, comment, correctedSQL);
        feedbackMap.put(queryId, feedback);
        
        // 如果用户提供了修正后的SQL，添加到黄金数据集
        if (correctedSQL != null && !correctedSQL.isEmpty()) {
            goldenDataSet.add(new GoldenData(queryId, correctedSQL));
        }
    }

    // 获取反馈统计
    public FeedbackStats getFeedbackStats() {
        int total = feedbackMap.size();
        int positive = 0;
        int negative = 0;
        
        for (Feedback feedback : feedbackMap.values()) {
            if (feedback.getRating() >= 4) {
                positive++;
            } else if (feedback.getRating() <= 2) {
                negative++;
            }
        }
        
        return new FeedbackStats(total, positive, negative);
    }

    // 获取黄金数据集
    public List<GoldenData> getGoldenDataSet() {
        return goldenDataSet;
    }

    // 分析Bad Case
    public List<BadCase> analyzeBadCases() {
        List<BadCase> badCases = new java.util.ArrayList<>();
        
        for (Map.Entry<String, Feedback> entry : feedbackMap.entrySet()) {
            Feedback feedback = entry.getValue();
            if (feedback.getRating() <= 2) {
                badCases.add(new BadCase(entry.getKey(), feedback.getComment(), feedback.getCorrectedSQL()));
            }
        }
        
        return badCases;
    }

    // 反馈类
    public static class Feedback {
        private String queryId;
        private int rating; // 1-5分
        private String comment;
        private String correctedSQL;

        public Feedback(String queryId, int rating, String comment, String correctedSQL) {
            this.queryId = queryId;
            this.rating = rating;
            this.comment = comment;
            this.correctedSQL = correctedSQL;
        }

        public String getQueryId() {
            return queryId;
        }

        public int getRating() {
            return rating;
        }

        public String getComment() {
            return comment;
        }

        public String getCorrectedSQL() {
            return correctedSQL;
        }
    }

    // 黄金数据类
    public static class GoldenData {
        private String queryId;
        private String correctedSQL;

        public GoldenData(String queryId, String correctedSQL) {
            this.queryId = queryId;
            this.correctedSQL = correctedSQL;
        }

        public String getQueryId() {
            return queryId;
        }

        public String getCorrectedSQL() {
            return correctedSQL;
        }
    }

    // 反馈统计类
    public static class FeedbackStats {
        private int total;
        private int positive;
        private int negative;

        public FeedbackStats(int total, int positive, int negative) {
            this.total = total;
            this.positive = positive;
            this.negative = negative;
        }

        public int getTotal() {
            return total;
        }

        public int getPositive() {
            return positive;
        }

        public int getNegative() {
            return negative;
        }

        public double getPositiveRate() {
            return total > 0 ? (double) positive / total : 0;
        }

        public double getNegativeRate() {
            return total > 0 ? (double) negative / total : 0;
        }
    }

    // Bad Case类
    public static class BadCase {
        private String queryId;
        private String comment;
        private String correctedSQL;

        public BadCase(String queryId, String comment, String correctedSQL) {
            this.queryId = queryId;
            this.comment = comment;
            this.correctedSQL = correctedSQL;
        }

        public String getQueryId() {
            return queryId;
        }

        public String getComment() {
            return comment;
        }

        public String getCorrectedSQL() {
            return correctedSQL;
        }
    }
}