package com.langcenter.service;

import com.langcenter.model.AiConsult;
import com.langcenter.model.Course;
import com.langcenter.repository.AiConsultRepository;
import com.langcenter.repository.CourseRepository;
import com.google.gson.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

/**
 * Convert từ GeminiService.java (Servlet) sang Spring Boot @Service.
 *
 * Thay đổi chính:
 *   1. Thêm @Service — Spring quản lý lifecycle, inject được vào Controller
 *   2. API key đọc từ application.properties thay vì db.properties
 *   3. CourseDAO → CourseRepository (inject qua constructor)
 *   4. saveHistory/getHistory → dùng AiConsultRepository thay JDBC thủ công
 *   5. Bỏ DBConnection, bỏ import javax.sql.*
 */
@Service
public class GeminiService {

    private static final String MODEL_NAME = "gemini-2.5-flash";
    private static final String API_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/"
        + MODEL_NAME + ":generateContent?key=";

    // Đọc từ application.properties: gemini.api.key=YOUR_KEY
    @Value("${gemini.api.key}")
    private String apiKey;

    private final CourseRepository    courseRepo;
    private final AiConsultRepository aiConsultRepo;

    public GeminiService(CourseRepository courseRepo,
                         AiConsultRepository aiConsultRepo) {
        this.courseRepo    = courseRepo;
        this.aiConsultRepo = aiConsultRepo;
    }

    // ─────────────────────────────────────────────────────
    // PUBLIC API
    // ─────────────────────────────────────────────────────

    /**
     * Tư vấn lộ trình học + lưu lịch sử.
     */
    public String consult(int studentId, String userMsg) throws Exception {
        List<Course> courses = courseRepo.findByActiveTrueOrderByIdDesc();
        String prompt    = buildPrompt(courses, userMsg);
        String aiResponse = callGeminiApi(prompt);
        saveHistory(studentId, userMsg, aiResponse);
        return aiResponse;
    }

    /**
     * Lấy lịch sử tư vấn — mới nhất trước, tối đa 20 dòng.
     * Trả về List<Map> để AiConsultController dùng trực tiếp trong Thymeleaf.
     */
    public List<Map<String, Object>> getHistory(int studentId) {
        List<Map<String, Object>> list = new ArrayList<>();
        aiConsultRepo.findTop20ByStudentIdOrderByCreatedAtDesc(studentId)
            .forEach(ac -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("user_message", ac.getUserMessage());
                row.put("ai_response",  ac.getAiResponse());
                row.put("model_used",   ac.getModelUsed());
                row.put("created_at",   ac.getCreatedAt() != null
                                        ? ac.getCreatedAt().toString() : "");
                list.add(row);
            });
        return list;
    }

    // ─────────────────────────────────────────────────────
    // PRIVATE HELPERS
    // ─────────────────────────────────────────────────────

    private String buildPrompt(List<Course> courses, String userMsg) {
        StringBuilder sb = new StringBuilder();
        sb.append("Bạn là tư vấn viên học thuật của trung tâm ngoại ngữ.\n");
        sb.append("Dưới đây là danh sách các khóa học hiện đang mở:\n\n");
        for (Course c : courses) {
            sb.append("• ").append(c.getName())
              .append(" | Cấp độ: ").append(c.getLevelName())
              .append(" | Thời lượng: ").append(c.getDurationWeeks()).append(" tuần")
              .append(" | Học phí: ").append(String.format("%,.0f", c.getTuitionFee()))
              .append(" VNĐ\n");
        }
        sb.append("\nHọc viên hỏi: ").append(userMsg).append("\n\n");
        sb.append("Hãy tư vấn lộ trình học phù hợp nhất. Trả lời bằng tiếng Việt, rõ ràng và thực tế.");
        return sb.toString();
    }

    private String callGeminiApi(String prompt) throws Exception {
        URL url = new URL(API_URL + apiKey);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);
        conn.setConnectTimeout(10_000);
        conn.setReadTimeout(30_000);

        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject content = new JsonObject();
        content.add("parts", parts);
        JsonArray contents = new JsonArray();
        contents.add(content);
        JsonObject body = new JsonObject();
        body.add("contents", contents);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.toString().getBytes("UTF-8"));
        }

        int status = conn.getResponseCode();
        InputStream is = (status >= 400) ? conn.getErrorStream() : conn.getInputStream();
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }

        if (status != 200) {
            throw new RuntimeException("Gemini API lỗi HTTP " + status + ": " + sb);
        }

        JsonObject json = JsonParser.parseString(sb.toString()).getAsJsonObject();
        return json.getAsJsonArray("candidates")
                   .get(0).getAsJsonObject()
                   .getAsJsonObject("content")
                   .getAsJsonArray("parts")
                   .get(0).getAsJsonObject()
                   .get("text").getAsString();
    }

    private void saveHistory(int studentId, String userMsg, String aiResponse) {
        try {
            AiConsult ac = new AiConsult();
            ac.setStudentId(studentId);
            ac.setUserMessage(userMsg);
            ac.setAiResponse(aiResponse);
            ac.setModelUsed(MODEL_NAME);
            aiConsultRepo.save(ac);
        } catch (Exception e) {
            System.err.println("[GeminiService] Lỗi lưu ai_consults: " + e.getMessage());
        }
    }
}
