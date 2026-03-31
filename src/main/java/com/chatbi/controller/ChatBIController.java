package com.chatbi.controller;

import com.chatbi.service.ChatBIService;
import com.chatbi.service.ChatBIService.ChatBIResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chatbi")
public class ChatBIController {
    private ChatBIService chatBIService;

    @Autowired
    public ChatBIController(ChatBIService chatBIService) {
        this.chatBIService = chatBIService;
    }

    // 处理用户查询
    @PostMapping("/query")
    public ChatBIResponse query(@RequestParam String question, @RequestParam String userId) {
        return chatBIService.processQuery(question, userId);
    }

    // 记录用户反馈
    @PostMapping("/feedback")
    public void feedback(@RequestParam String queryId, @RequestParam int rating, @RequestParam String comment, @RequestParam(required = false) String correctedSQL) {
        chatBIService.recordFeedback(queryId, rating, comment, correctedSQL);
    }

    // 获取反馈统计
    @GetMapping("/feedback/stats")
    public Object getFeedbackStats() {
        return chatBIService.getFeedbackStats();
    }

    // 分析Bad Case
    @GetMapping("/feedback/badcases")
    public List<?> analyzeBadCases() {
        return chatBIService.analyzeBadCases();
    }
}