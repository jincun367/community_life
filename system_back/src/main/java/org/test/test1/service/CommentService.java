package org.test.test1.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.test.test1.entity.Comment;
import org.test.test1.entity.Post;
import org.test.test1.mapper.CommentMapper;
import org.test.test1.mapper.PostMapper;

import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private PostMapper postMapper;

    public Comment publish(Integer postId, Integer userId, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("评论内容不能为空");
        }
        if (content.trim().length() > 500) {
            throw new RuntimeException("评论内容不能超过500字");
        }
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(content.trim());
        commentMapper.insert(comment);
        postMapper.incrementCommentCount(postId);
        return commentMapper.findById(comment.getId());
    }

    public List<Comment> findByPostId(Integer postId) {
        return commentMapper.findByPostId(postId);
    }

    public boolean deleteComment(Integer commentId, Integer userId, String role) {
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        if (!"admin".equals(role) && !comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除他人评论");
        }
        commentMapper.deleteById(commentId);
        postMapper.decrementCommentCount(comment.getPostId());
        return true;
    }
}