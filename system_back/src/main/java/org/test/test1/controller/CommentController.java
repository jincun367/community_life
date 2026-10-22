package org.test.test1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.test.test1.entity.Comment;
import org.test.test1.service.CommentService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@Tag(name = "评论模块", description = "帖子评论发表、查询、删除接口")
@RestController
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/publish")
    @Operation(summary = "发表评论", description = "对指定帖子发表评论")
    public Map<String, Object> publish(@RequestBody Map<String, Object> data, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");

        Object postIdObj = data.get("postId");
        String content = (String) data.get("content");

        if (postIdObj == null) {
            result.put("code", 400);
            result.put("msg", "缺少帖子ID");
            return result;
        }

        Integer postId;
        try {
            postId = Integer.parseInt(postIdObj.toString());
        } catch (NumberFormatException e) {
            result.put("code", 400);
            result.put("msg", "帖子ID格式错误");
            return result;
        }

        try {
            Comment comment = commentService.publish(postId, userId, content);
            result.put("code", 200);
            result.put("msg", "评论成功");
            result.put("data", comment);
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    @GetMapping("/list/{postId}")
    @Operation(summary = "获取帖子评论列表", description = "根据帖子ID查询所有评论")
    public Map<String, Object> list(@PathVariable Integer postId) {
        Map<String, Object> result = new HashMap<>();
        List<Comment> list = commentService.findByPostId(postId);
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除评论", description = "删除自己发表的评论，管理员可删除任意评论")
    public Map<String, Object> delete(@PathVariable Integer id, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        try {
            commentService.deleteComment(id, userId, role);
            result.put("code", 200);
            result.put("msg", "删除成功");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("msg", e.getMessage());
        }
        return result;
    }
}