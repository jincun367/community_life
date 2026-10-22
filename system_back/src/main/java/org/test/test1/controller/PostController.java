package org.test.test1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.test.test1.entity.Post;
import org.test.test1.service.PostService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@Tag(name = "社区帖子模块", description = "社区圈帖子发布、浏览、点赞接口")
@RestController
@RequestMapping("/post")
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping("/publish")
    @Operation(summary = "发布帖子", description = "在社区圈发布一篇新帖子")
    public Map<String, Object> publish(
            @RequestParam("title") String title,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "category", required = false) String category,
            HttpServletRequest request) {

        Map<String, Object> result = new HashMap<>();
        Integer authorId = (Integer) request.getAttribute("userId");

        try {
            boolean success = postService.publish(title, content, category, authorId);
            if (success) {
                result.put("code", 200);
                result.put("msg", "发布成功");
            } else {
                result.put("code", 500);
                result.put("msg", "发布失败，请稍后重试");
            }
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    @GetMapping("/list")
    @Operation(summary = "获取帖子列表", description = "查询所有正常帖子，支持按分类筛选")
    public List<Post> list(@RequestParam(value = "category", required = false) String category,
                           HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (category != null && !category.isEmpty()) {
            return postService.findByCategory(category, userId);
        }
        return postService.findAll(userId);
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "获取帖子详情", description = "根据ID查询帖子详情")
    public Map<String, Object> detail(@PathVariable Integer id, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            Post post = postService.findById(id, userId);
            result.put("code", 200);
            result.put("data", post);
        } catch (RuntimeException e) {
            result.put("code", 404);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的帖子", description = "查询当前用户发布的帖子")
    public List<Post> myPosts(HttpServletRequest request) {
        Integer authorId = (Integer) request.getAttribute("userId");
        Integer userId = authorId;
        return postService.findByAuthorId(authorId, userId);
    }

    @PostMapping("/like/{id}")
    @Operation(summary = "点赞帖子", description = "对帖子进行点赞")
    public Map<String, Object> like(@PathVariable Integer id, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        try {
            postService.likePost(id, userId);
            result.put("code", 200);
            result.put("msg", "点赞成功");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    @PostMapping("/unlike/{id}")
    @Operation(summary = "取消点赞", description = "取消对帖子的点赞")
    public Map<String, Object> unlike(@PathVariable Integer id, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        try {
            postService.unlikePost(id, userId);
            result.put("code", 200);
            result.put("msg", "取消点赞成功");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除帖子", description = "删除自己发布的帖子，管理员可删除任意帖子")
    public Map<String, Object> delete(@PathVariable Integer id, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        try {
            postService.deletePost(id, userId, role);
            result.put("code", 200);
            result.put("msg", "删除成功");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("msg", e.getMessage());
        }
        return result;
    }
}