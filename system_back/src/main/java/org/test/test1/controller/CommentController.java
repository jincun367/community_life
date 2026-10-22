package org.test.test1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.test.test1.common.Result;
import org.test.test1.entity.Comment;
import org.test.test1.service.CommentService;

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
    public Result<Comment> publish(@RequestBody Map<String, Object> data, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");

        Object postIdObj = data.get("postId");
        String content = (String) data.get("content");

        if (postIdObj == null) {
            return Result.fail(400, "缺少帖子ID");
        }

        Integer postId;
        try {
            postId = Integer.parseInt(postIdObj.toString());
        } catch (NumberFormatException e) {
            return Result.fail(400, "帖子ID格式错误");
        }

        try {
            Comment comment = commentService.publish(postId, userId, content);
            return Result.ok("评论成功", comment);
        } catch (RuntimeException e) {
            return Result.fail(400, e.getMessage());
        }
    }

    @GetMapping("/list/{postId}")
    @Operation(summary = "获取帖子评论列表", description = "根据帖子ID查询所有评论")
    public Result<List<Comment>> list(@PathVariable Integer postId) {
        List<Comment> list = commentService.findByPostId(postId);
        return Result.ok(list);
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除评论", description = "删除自己发表的评论，管理员可删除任意评论")
    public Result<Void> delete(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        try {
            commentService.deleteComment(id, userId, role);
            return Result.ok("删除成功");
        } catch (RuntimeException e) {
            return Result.fail(400, e.getMessage());
        }
    }
}
