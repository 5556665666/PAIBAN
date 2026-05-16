package com.example.schedule.service;

import com.example.schedule.config.DeepSeekProperties;
import com.example.schedule.entity.*;
import com.example.schedule.repository.LeaveRequestRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeepSeekScheduleService {

    private final DeepSeekProperties properties;
    private final LeaveRequestRepository leaveRequestRepository;
    private final ObjectMapper objectMapper;

    public List<AiAssignment> generateSchedule(
            LocalDate startDate,
            LocalDate endDate,
            List<Employee> employees,
            List<Position> positions,
            List<ShiftTemplate> shifts,
            Map<Long, List<Long>> employeePositions,
            Map<Long, List<String>> employeeShiftTags,
            List<PositionStaffing> staffingList) {

        if (properties.getApiKey() == null || properties.getApiKey().equals("YOUR_DEEPSEEK_API_KEY")) {
            log.warn("DeepSeek API Key 未配置，跳过AI排班");
            return null;
        }

        String prompt = buildPrompt(startDate, endDate, employees, positions, shifts,
                employeePositions, employeeShiftTags, staffingList);

        try {
            String response = callDeepSeek(prompt);
            return parseResponse(response, shifts);
        } catch (Exception e) {
            log.error("DeepSeek AI排班失败: {}", e.getMessage(), e);
            return null;
        }
    }

    private String buildPrompt(
            LocalDate startDate,
            LocalDate endDate,
            List<Employee> employees,
            List<Position> positions,
            List<ShiftTemplate> shifts,
            Map<Long, List<Long>> employeePositions,
            Map<Long, List<String>> employeeShiftTags,
            List<PositionStaffing> staffingList) {

        StringBuilder sb = new StringBuilder();
        sb.append("你是一个专业的排班系统AI。请根据以下信息生成一份合理的排班表。\n\n");

        sb.append("## 排班周期\n");
        sb.append("开始日期: ").append(startDate).append("\n");
        sb.append("结束日期: ").append(endDate).append("\n\n");

        sb.append("## 可用班次\n");
        for (ShiftTemplate s : shifts) {
            sb.append("- 班次ID=").append(s.getId()).append(", 名称=").append(s.getName())
                    .append(", 代码=").append(s.getCode())
                    .append(", 时间=").append(s.getStartTime()).append("-").append(s.getEndTime());
            if (Boolean.TRUE.equals(s.getIsCrossDay())) sb.append("(跨天)");
            sb.append("\n");
        }
        sb.append("- 休息日: 不安排任何班次\n\n");

        sb.append("## 员工信息\n");
        for (Employee emp : employees) {
            sb.append("- 员工ID=").append(emp.getId())
                    .append(", 姓名=").append(emp.getName())
                    .append(", 工号=").append(emp.getEmployeeNo());

            List<Long> empPos = employeePositions.getOrDefault(emp.getId(), Collections.emptyList());
            if (!empPos.isEmpty()) {
                sb.append(", 可胜任岗位ID=").append(empPos);
            }

            List<String> tags = employeeShiftTags.getOrDefault(emp.getId(), Collections.emptyList());
            if (!tags.isEmpty()) {
                sb.append(", 可上班次代码=").append(tags);
            }
            sb.append("\n");
        }
        sb.append("\n");

        sb.append("## 岗位及人员需求\n");
        Map<Long, String> positionNameMap = new HashMap<>();
        for (Position p : positions) {
            positionNameMap.put(p.getId(), p.getName());
        }
        for (PositionStaffing ps : staffingList) {
            String posName = positionNameMap.getOrDefault(ps.getPositionId(), "未知");
            String shiftName = shifts.stream()
                    .filter(s -> s.getId().equals(ps.getShiftId()))
                    .map(ShiftTemplate::getName).findFirst().orElse("未知");
            sb.append("- 岗位ID=").append(ps.getPositionId())
                    .append("(").append(posName).append(")")
                    .append(", 班次ID=").append(ps.getShiftId())
                    .append("(").append(shiftName).append(")")
                    .append(", 最少").append(ps.getMinCount()).append("人")
                    .append(", 目标").append(ps.getTargetCount()).append("人")
                    .append(", 最多").append(ps.getMaxCount()).append("人\n");
        }
        sb.append("\n");

        List<LeaveRequest> approvedLeaves = leaveRequestRepository
                .findByStartDateBetweenAndStatus(startDate, endDate, LeaveRequest.Status.APPROVED);
        if (!approvedLeaves.isEmpty()) {
            sb.append("## 已批准的请假（这些员工在请假期间不可排班）\n");
            for (LeaveRequest lr : approvedLeaves) {
                String empName = employees.stream()
                        .filter(e -> e.getId().equals(lr.getEmployeeId()))
                        .map(Employee::getName).findFirst().orElse("未知");
                sb.append("- 员工ID=").append(lr.getEmployeeId())
                        .append("(").append(empName).append(")")
                        .append(", 请假类型=").append(lr.getType())
                        .append(", 请假期间=").append(lr.getStartDate()).append(" 至 ").append(lr.getEndDate())
                        .append("\n");
            }
            sb.append("\n");
        }

        sb.append("## 排班规则（必须严格遵守）\n");
        sb.append("1. 每个员工每天最多只能安排一个班次，或者休息\n");
        sb.append("2. 请假期间的员工不可排班，必须设为休息\n");
        sb.append("3. 每个员工每周至少休息1天\n");
        sb.append("4. 员工只能被分配到其可胜任的岗位\n");
        sb.append("5. 员工只能被分配到其可上的班次（如果有班次标签限制）\n");
        sb.append("6. 尽量让每个员工在一周内轮换不同班次，避免连续多天同一班次\n");
        sb.append("7. 避免连续上晚班或夜班超过3天\n");
        sb.append("8. 每个岗位每个班次的人数应尽量达到目标人数\n");
        sb.append("9. 优先满足最少人数要求\n\n");

        sb.append("## 输出格式\n");
        sb.append("请严格按照以下JSON格式输出排班结果，不要输出任何其他内容：\n");
        sb.append("```json\n");
        sb.append("[\n");
        sb.append("  {\"employeeId\": 1, \"date\": \"").append(startDate).append("\", \"shiftId\": 1},\n");
        sb.append("  {\"employeeId\": 1, \"date\": \"").append(startDate.plusDays(1)).append("\", \"shiftId\": null},\n");
        sb.append("  ...\n");
        sb.append("]\n");
        sb.append("```\n");
        sb.append("其中 shiftId 为 null 表示休息日。每个员工每天必须有一条记录。\n");

        return sb.toString();
    }

    private String callDeepSeek(String prompt) {
        RestClient restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + properties.getApiKey())
                .defaultHeader("Content-Type", "application/json")
                .build();

        Map<String, Object> requestBody = Map.of(
                "model", properties.getModel(),
                "messages", List.of(
                        Map.of("role", "system", "content", "你是一个专业的排班系统AI助手。请严格按照用户要求的JSON格式输出，不要输出任何其他内容。"),
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.3,
                "max_tokens", 4096
        );

        log.info("调用DeepSeek API: model={}", properties.getModel());

        String responseBody = restClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        String content;
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            content = root.path("choices").path(0).path("message").path("content").asText();
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            log.error("解析DeepSeek响应失败: {}", e.getMessage());
            throw new RuntimeException("解析AI响应失败", e);
        }

        log.info("DeepSeek API响应长度: {}", content.length());
        log.debug("DeepSeek API响应内容: {}", content.length() > 500 ? content.substring(0, 500) + "..." : content);

        return content;
    }

    private List<AiAssignment> parseResponse(String content, List<ShiftTemplate> shifts) {
        String json = content;
        int jsonStart = content.indexOf("[");
        int jsonEnd = content.lastIndexOf("]");
        if (jsonStart >= 0 && jsonEnd > jsonStart) {
            json = content.substring(jsonStart, jsonEnd + 1);
        }

        try {
            JsonNode array = objectMapper.readTree(json);
            List<AiAssignment> result = new ArrayList<>();
            for (JsonNode node : array) {
                Long employeeId = node.path("employeeId").asLong();
                String date = node.path("date").asText();
                Long shiftId = node.has("shiftId") && !node.get("shiftId").isNull()
                        ? node.get("shiftId").asLong() : null;

                result.add(new AiAssignment(employeeId, date, shiftId));
            }
            log.info("解析AI排班结果: {}条记录", result.size());
            return result;
        } catch (Exception e) {
            log.error("解析AI排班结果失败: {}", e.getMessage());
            log.debug("原始响应: {}", content);
            return null;
        }
    }

    public record AiAssignment(Long employeeId, String date, Long shiftId) {}
}
