package org.test.test1.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.test.test1.entity.Post;
import org.test.test1.mapper.PostLikeMapper;
import org.test.test1.mapper.PostMapper;

import java.util.List;

@Service
public class PostService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostLikeMapper postLikeMapper;

    private static final String[] VALID_CATEGORIES = {
        "好物分享", "失物招领", "闲聊专区", "学习交流", "活动通知", "求助问答"
    };

    public boolean publish(String title, String content, String category, Integer authorId) {
        if (title == null || title.trim().isEmpty()) {
            throw new RuntimeException("帖子标题不能为空");
        }
        if (title.trim().length() > 200) {
            throw new RuntimeException("帖子标题不能超过200字");
        }
        if (category != null && !category.isEmpty()) {
            boolean valid = false;
            for (String c : VALID_CATEGORIES) {
                if (c.equals(category)) {
                    valid = true;
                    break;
                }
            }
            if (!valid) {
                throw new RuntimeException("无效的帖子分类");
            }
        }

        Post post = new Post();
        post.setTitle(title.trim());
        post.setContent(content);
        post.setCategory(category);
        post.setAuthorId(authorId);

        return postMapper.insert(post) > 0;
    }

    public List<Post> findAll(Integer userId) {
        List<Post> list = postMapper.findAll();
        fillLikedStatus(list, userId);
        return list;
    }

    public List<Post> findByCategory(String category, Integer userId) {
        List<Post> list = postMapper.findByCategory(category);
        fillLikedStatus(list, userId);
        return list;
    }

    public Post findById(Integer id, Integer userId) {
        Post post = postMapper.findById(id);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        post.setLiked(userId != null && postLikeMapper.existsByPostIdAndUserId(id, userId) > 0);
        return post;
    }

    public List<Post> findByAuthorId(Integer authorId, Integer userId) {
        List<Post> list = postMapper.findByAuthorId(authorId);
        fillLikedStatus(list, userId);
        return list;
    }

    private void fillLikedStatus(List<Post> list, Integer userId) {
        if (userId == null) {
            for (Post p : list) {
                p.setLiked(false);
            }
            return;
        }
        for (Post p : list) {
            p.setLiked(postLikeMapper.existsByPostIdAndUserId(p.getId(), userId) > 0);
        }
    }

    public boolean likePost(Integer postId, Integer userId) {
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        if (postLikeMapper.existsByPostIdAndUserId(postId, userId) > 0) {
            return true;
        }
        postLikeMapper.insert(postId, userId);
        postMapper.incrementLikeCount(postId);
        return true;
    }

    public boolean unlikePost(Integer postId, Integer userId) {
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        if (postLikeMapper.existsByPostIdAndUserId(postId, userId) == 0) {
            return true;
        }
        postLikeMapper.delete(postId, userId);
        postMapper.decrementLikeCount(postId);
        return true;
    }

    public boolean deletePost(Integer postId, Integer userId, String role) {
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        if (!"admin".equals(role) && !post.getAuthorId().equals(userId)) {
            throw new RuntimeException("无权删除他人帖子");
        }
        return postMapper.deleteById(postId) > 0;
    }
}