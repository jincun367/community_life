package org.test.test1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.test.test1.entity.Dispute;
import org.test.test1.service.DisputeService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@Tag(name = "正义法庭模块", description = "纠纷案件发布、投票接口")
@RestController
@RequestMapping("/dispute")
public class DisputeController {

    @Autowired
    private DisputeService disputeService;

    @PostMapping("/publish")
    @Operation(summary = "发布纠纷案件", description = "创建一个新的纠纷案件，投票有效期24小时")
    public Map<String, Object> publish(@RequestBody Map<String, String> data, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");

        String title = data.get("title");
        String description = data.get("description");
        String optionA = data.get("optionA");
        String optionB = data.get("optionB");

        if (title == null || title.trim().isEmpty()) {
            result.put("code", 400);
            result.put("msg", "请输入案件标题");
            return result;
        }
        if (optionA == null || optionA.trim().isEmpty()) {
            result.put("code", 400);
            result.put("msg", "请输入选项A");
            return result;
        }
        if (optionB == null || optionB.trim().isEmpty()) {
            result.put("code", 400);
            result.put("msg", "请输入选项B");
            return result;
        }

        boolean success = disputeService.publish(title, description, optionA, optionB, userId);
        if (success) {
            result.put("code", 200);
            result.put("msg", "发布成功");
        } else {
            result.put("code", 500);
            result.put("msg", "发布失败，请稍后重试");
        }
        return result;
    }

    @GetMapping("/list")
    @Operation(summary = "获取案件列表", description = "获取所有纠纷案件列表")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        List<Dispute> list = disputeService.findAll();
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "获取案件详情", description = "根据ID获取案件详情及投票统计")
    public Map<String, Object> detail(@PathVariable Integer id, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Dispute dispute = disputeService.getDetail(id);
        if (dispute == null) {
            result.put("code", 404);
            result.put("msg", "案件不存在");
            return result;
        }

        int[] counts = disputeService.getVoteCounts(id);
        Map<String, Object> data = new HashMap<>();
        data.put("dispute", dispute);
        data.put("countA", counts[0]);
        data.put("countB", counts[1]);

        Integer userId = (Integer) request.getAttribute("userId");
        data.put("isCreator", dispute.getCreatorId().equals(userId));

        result.put("code", 200);
        result.put("data", data);
        return result;
    }

    @PostMapping("/vote")
    @Operation(summary = "投票", description = "对纠纷案件进行投票")
    public Map<String, Object> vote(@RequestBody Map<String, String> data, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");

        String disputeIdStr = data.get("disputeId");
        String choice = data.get("choice");

        if (disputeIdStr == null) {
            result.put("code", 400);
            result.put("msg", "缺少案件ID");
            return result;
        }
        if (choice == null || (!choice.equals("A") && !choice.equals("B"))) {
            result.put("code", 400);
            result.put("msg", "请选择A或B");
            return result;
        }

        Integer disputeId = Integer.parseInt(disputeIdStr);
        String error = disputeService.vote(disputeId, userId, choice);

        if (error != null) {
            result.put("code", 400);
            result.put("msg", error);
        } else {
            result.put("code", 200);
            result.put("msg", "投票成功");
        }
        return result;
    }

    @GetMapping("/my")
    @Operation(summary = "我的案件", description = "获取当前用户发布的纠纷案件")
    public Map<String, Object> myDisputes(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        List<Dispute> list = disputeService.findByCreatorId(userId);
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除案件", description = "删除自己发布的纠纷案件，管理员可删除任意案件")
    public Map<String, Object> delete(@PathVariable Integer id, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        try {
            disputeService.deleteDispute(id, userId, role);
            result.put("code", 200);
            result.put("msg", "删除成功");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("msg", e.getMessage());
        }
        return result;
    }
}