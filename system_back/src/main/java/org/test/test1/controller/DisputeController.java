package org.test.test1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.test.test1.common.Result;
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
    public Result<Void> publish(@RequestBody Map<String, String> data, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");

        String title = data.get("title");
        String description = data.get("description");
        String optionA = data.get("optionA");
        String optionB = data.get("optionB");

        if (title == null || title.trim().isEmpty()) {
            return Result.fail(400, "请输入案件标题");
        }
        if (optionA == null || optionA.trim().isEmpty()) {
            return Result.fail(400, "请输入选项A");
        }
        if (optionB == null || optionB.trim().isEmpty()) {
            return Result.fail(400, "请输入选项B");
        }

        boolean success = disputeService.publish(title, description, optionA, optionB, userId);
        if (success) {
            return Result.ok("发布成功");
        }
        return Result.fail(500, "发布失败，请稍后重试");
    }

    @GetMapping("/list")
    @Operation(summary = "获取案件列表", description = "获取所有纠纷案件列表")
    public Result<List<Dispute>> list() {
        List<Dispute> list = disputeService.findAll();
        return Result.ok(list);
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "获取案件详情", description = "根据ID获取案件详情及投票统计")
    public Result<Map<String, Object>> detail(@PathVariable Integer id, HttpServletRequest request) {
        Dispute dispute = disputeService.getDetail(id);
        if (dispute == null) {
            return Result.fail(404, "案件不存在");
        }

        int[] counts = disputeService.getVoteCounts(id);
        Map<String, Object> data = new HashMap<>();
        data.put("dispute", dispute);
        data.put("countA", counts[0]);
        data.put("countB", counts[1]);

        Integer userId = (Integer) request.getAttribute("userId");
        data.put("isCreator", dispute.getCreatorId().equals(userId));

        return Result.ok(data);
    }

    @PostMapping("/vote")
    @Operation(summary = "投票", description = "对纠纷案件进行投票")
    public Result<Void> vote(@RequestBody Map<String, String> data, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");

        String disputeIdStr = data.get("disputeId");
        String choice = data.get("choice");

        if (disputeIdStr == null) {
            return Result.fail(400, "缺少案件ID");
        }
        if (choice == null || (!choice.equals("A") && !choice.equals("B"))) {
            return Result.fail(400, "请选择A或B");
        }

        Integer disputeId = Integer.parseInt(disputeIdStr);
        String error = disputeService.vote(disputeId, userId, choice);

        if (error != null) {
            return Result.fail(400, error);
        }
        return Result.ok("投票成功");
    }

    @GetMapping("/my")
    @Operation(summary = "我的案件", description = "获取当前用户发布的纠纷案件")
    public Result<List<Dispute>> myDisputes(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        List<Dispute> list = disputeService.findByCreatorId(userId);
        return Result.ok(list);
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除案件", description = "删除自己发布的纠纷案件，管理员可删除任意案件")
    public Result<Void> delete(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        try {
            disputeService.deleteDispute(id, userId, role);
            return Result.ok("删除成功");
        } catch (RuntimeException e) {
            return Result.fail(400, e.getMessage());
        }
    }
}
