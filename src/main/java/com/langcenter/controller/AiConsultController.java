package com.langcenter.controller;

import com.langcenter.security.AuthHelper;
import com.langcenter.service.GeminiService;
import com.google.gson.Gson;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/student/ai-consult")
public class AiConsultController {

    private final GeminiService geminiService;
    private final Gson gson = new Gson();

    public AiConsultController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @GetMapping
    public String chatPage(Model model) {
        int studentId = AuthHelper.getCurrentUserId();
        try {
            model.addAttribute("history", geminiService.getHistory(studentId));
        } catch (Exception e) {
            model.addAttribute("history", Collections.emptyList());
        }
        return "student/chatbot";
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public String chat(@RequestParam String question) {
        Map<String, String> result = new HashMap<>();
        if (question == null || question.trim().isEmpty()) {
            result.put("error", "Câu hỏi không được để trống.");
            return gson.toJson(result);
        }
        try {
            String answer = geminiService.consult(AuthHelper.getCurrentUserId(), question.trim());
            result.put("answer", answer);
        } catch (Exception e) {
            result.put("error", "Lỗi AI: " + e.getMessage());
        }
        return gson.toJson(result);
    }
}