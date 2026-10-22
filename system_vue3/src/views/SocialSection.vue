<script setup>
import { ref, computed, onMounted, nextTick } from "vue";
import { publishPost, getPostList, likePost, unlikePost, deletePost } from "@/untils/PostRequest";
import { publishComment, getCommentList, deleteComment } from "@/untils/CommentRequest";
import { useUserStore } from "@/stores/user";

const userStore = useUserStore();

const categories = ["全部", "好物分享", "失物招领", "闲聊专区", "学习交流", "活动通知", "求助问答"];

const posts = ref([]);
const loading = ref(true);
const error = ref("");

const activeCategory = ref("全部");
const searchKeyword = ref("");

const showPublishModal = ref(false);
const publishForm = ref({
  title: "",
  content: "",
  category: "",
});
const publishError = ref("");
const publishSuccess = ref("");
const publishing = ref(false);

const showDetailModal = ref(false);
const detailPost = ref(null);

const comments = ref([]);
const commentInput = ref("");
const commentSubmitting = ref(false);
const commentTextareaRef = ref(null);

const filteredPosts = computed(() => {
  let result = posts.value;
  if (activeCategory.value !== "全部") {
    result = result.filter((p) => p.category === activeCategory.value);
  }
  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.trim().toLowerCase();
    result = result.filter(
      (p) =>
        (p.title && p.title.toLowerCase().includes(keyword)) ||
        (p.content && p.content.toLowerCase().includes(keyword))
    );
  }
  return result;
});

const selectCategory = (cat) => {
  activeCategory.value = cat;
};

const clearSearch = () => {
  searchKeyword.value = "";
};

const loadPosts = async () => {
  loading.value = true;
  error.value = "";
  try {
    const res = await getPostList();
    posts.value = res.code === 200 ? res.data || [] : [];
    if (res.code !== 200) {
      error.value = res.msg || "加载失败";
    }
  } catch {
    error.value = "加载失败，请稍后重试";
  } finally {
    loading.value = false;
  }
};

const openPublishModal = () => {
  publishForm.value = { title: "", content: "", category: "" };
  publishError.value = "";
  publishSuccess.value = "";
  showPublishModal.value = true;
};

const closePublishModal = () => {
  showPublishModal.value = false;
};

const handlePublish = async () => {
  publishError.value = "";
  publishSuccess.value = "";

  if (!publishForm.value.title.trim()) {
    publishError.value = "请输入帖子标题";
    return;
  }

  publishing.value = true;
  try {
    const params = new URLSearchParams();
    params.append("title", publishForm.value.title);
    params.append("content", publishForm.value.content || "");
    params.append("category", publishForm.value.category || "");

    const res = await publishPost(params);
    if (res.code === 200) {
      publishSuccess.value = "发布成功！";
      setTimeout(() => {
        closePublishModal();
        loadPosts();
      }, 1000);
    } else {
      publishError.value = res.msg || "发布失败";
    }
  } catch {
    publishError.value = "网络错误，请稍后重试";
  } finally {
    publishing.value = false;
  }
};

const openDetail = async (post) => {
  detailPost.value = post;
  showDetailModal.value = true;
  comments.value = [];
  commentInput.value = "";
  try {
    const res = await getCommentList(post.id);
    if (res.code === 200) {
      comments.value = res.data || [];
    }
  } catch (err) {
    console.error("加载评论失败:", err);
  }
};

const closeDetail = () => {
  showDetailModal.value = false;
  detailPost.value = null;
  comments.value = [];
  commentInput.value = "";
};

const focusCommentInput = () => {
  nextTick(() => {
    commentTextareaRef.value?.focus();
  });
};

const handlePublishComment = async () => {
  const content = commentInput.value.trim();
  if (!content) return;
  if (!detailPost.value) return;

  commentSubmitting.value = true;
  try {
    const res = await publishComment({ postId: detailPost.value.id, content });
    if (res.code === 200) {
      commentInput.value = "";
      if (res.data) {
        comments.value.unshift(res.data);
      } else {
        const listRes = await getCommentList(detailPost.value.id);
        if (listRes.code === 200) {
          comments.value = listRes.data || [];
        }
      }
      detailPost.value.commentCount = (detailPost.value.commentCount || 0) + 1;
    } else {
      alert(res.msg || "评论失败");
    }
  } catch (err) {
    console.error("评论失败:", err);
    alert("评论失败，请稍后重试");
  } finally {
    commentSubmitting.value = false;
  }
};

const handleDeleteComment = async (comment) => {
  if (!confirm("确定要删除这条评论吗？")) return;
  try {
    const res = await deleteComment(comment.id);
    if (res.code === 200) {
      comments.value = comments.value.filter((c) => c.id !== comment.id);
      if (detailPost.value) {
        detailPost.value.commentCount = Math.max(0, (detailPost.value.commentCount || 1) - 1);
      }
    } else {
      alert(res.msg || "删除失败");
    }
  } catch (err) {
    console.error("删除评论失败:", err);
    alert("删除失败，请稍后重试");
  }
};

const handleLike = async (post) => {
  try {
    if (post.liked) {
      await unlikePost(post.id);
      post.likeCount = Math.max(0, post.likeCount - 1);
      post.liked = false;
    } else {
      await likePost(post.id);
      post.likeCount = post.likeCount + 1;
      post.liked = true;
    }
  } catch (err) {
    console.error("点赞操作失败:", err);
  }
};

const handleDelete = async (post) => {
  if (!confirm("确定要删除这条帖子吗？")) return;
  try {
    const res = await deletePost(post.id);
    if (res.code === 200) {
      posts.value = posts.value.filter((p) => p.id !== post.id);
      if (detailPost.value && detailPost.value.id === post.id) {
        closeDetail();
      }
    }
  } catch (err) {
    console.error("删除失败:", err);
  }
};

const formatTime = (timeStr) => {
  if (!timeStr) return "";
  const date = new Date(timeStr);
  const now = new Date();
  const diff = now - date;
  const minutes = Math.floor(diff / 60000);
  const hours = Math.floor(diff / 3600000);
  const days = Math.floor(diff / 86400000);

  if (minutes < 1) return "刚刚";
  if (minutes < 60) return `${minutes}分钟前`;
  if (hours < 24) return `${hours}小时前`;
  if (days < 30) return `${days}天前`;
  return date.toLocaleDateString("zh-CN");
};

const categoryColor = (cat) => {
  const map = {
    "好物分享": "#e67e22",
    "失物招领": "#e74c3c",
    "闲聊专区": "#3498db",
    "学习交流": "#2ecc71",
    "活动通知": "#9b59b6",
    "求助问答": "#1abc9c",
  };
  return map[cat] || "#999";
};

onMounted(() => {
  loadPosts();
});
</script>

<template>
  <section class="page-container">
    <div class="page-header">
      <h1>社交圈</h1>
      <div class="header-actions">
        <button class="retry-btn" v-if="error" @click="loadPosts">重新加载</button>
        <button class="publish-btn" @click="openPublishModal">+ 发布帖子</button>
      </div>
    </div>

    <div class="filter-bar" v-if="!loading && !error && posts.length > 0">
      <div class="search-box">
        <span class="search-icon">🔍</span>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索帖子标题或内容..."
          class="search-input"
        />
        <span class="clear-icon" v-if="searchKeyword" @click="clearSearch">✕</span>
      </div>
      <div class="category-bar">
        <button
          v-for="cat in categories"
          :key="cat"
          class="category-btn"
          :class="{ active: activeCategory === cat }"
          @click="selectCategory(cat)"
        >
          {{ cat }}
        </button>
      </div>
    </div>

    <div class="result-info" v-if="!loading && !error && posts.length > 0">
      共 <span class="count">{{ filteredPosts.length }}</span> 条帖子
      <span v-if="activeCategory !== '全部' || searchKeyword">（已筛选）</span>
    </div>

    <div class="post-list" v-if="!loading && !error && filteredPosts.length > 0">
      <div class="post-card" v-for="post in filteredPosts" :key="post.id" @click="openDetail(post)">
        <div class="card-header">
          <div class="author-info">
            <span class="author-avatar">{{ post.authorName?.charAt(0) || "匿" }}</span>
            <span class="author-name">{{ post.authorName || "匿名用户" }}</span>
          </div>
          <div class="card-meta">
            <span class="category-tag" :style="{ background: categoryColor(post.category) }">
              {{ post.category }}
            </span>
            <span class="time-text">{{ formatTime(post.createdAt) }}</span>
          </div>
        </div>
        <div class="card-body">
          <h3 class="card-title">{{ post.title }}</h3>
          <p class="card-content">{{ post.content }}</p>
        </div>
        <div class="card-footer">
          <button class="action-btn" :class="{ liked: post.liked }" @click.stop="handleLike(post)">
            <span>❤️</span>
            <span>{{ post.likeCount || 0 }}</span>
          </button>
          <button class="action-btn comment-btn" @click.stop="openDetail(post); focusCommentInput()">
            <span>💬</span>
            <span>{{ post.commentCount || 0 }}</span>
          </button>
          <button
            v-if="post.authorId === userStore.userInfo?.id || userStore.userInfo?.role === 'admin'"
            class="btn-delete"
            @click.stop="handleDelete(post)"
          >
            删除
          </button>
        </div>
      </div>
    </div>

    <div class="skeleton-list" v-if="loading">
      <div class="skeleton-card" v-for="n in 4" :key="n">
        <div class="skeleton-header">
          <div class="skeleton-avatar"></div>
          <div class="skeleton-line skeleton-name"></div>
        </div>
        <div class="skeleton-line skeleton-title"></div>
        <div class="skeleton-line skeleton-content"></div>
      </div>
    </div>

    <div class="empty-state" v-if="!loading && !error && posts.length === 0">
      <div class="empty-icon">💬</div>
      <p>还没有帖子，快来发布第一条吧！</p>
      <button class="go-publish-btn" @click="openPublishModal">去发布</button>
    </div>

    <div class="empty-state" v-if="!loading && !error && posts.length > 0 && filteredPosts.length === 0">
      <div class="empty-icon">🔍</div>
      <p>没有找到匹配的帖子</p>
      <p class="empty-hint">尝试更换筛选条件或搜索关键词</p>
    </div>

    <div class="error-state" v-if="!loading && error">
      <p>{{ error }}</p>
    </div>

    <div class="modal-overlay" v-if="showPublishModal" @click.self="closePublishModal">
      <div class="modal-content">
        <div class="modal-header">
          <h2>发布帖子</h2>
          <button class="modal-close" @click="closePublishModal">✕</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>帖子标题 <span class="required">*</span></label>
            <input
              v-model="publishForm.title"
              type="text"
              placeholder="请输入帖子标题"
              maxlength="200"
            />
          </div>
          <div class="form-group">
            <label>帖子内容</label>
            <textarea
              v-model="publishForm.content"
              placeholder="分享你的想法..."
              rows="5"
            ></textarea>
          </div>
          <div class="form-group">
            <label>帖子分类</label>
            <select v-model="publishForm.category">
              <option value="">请选择分类</option>
              <option v-for="cat in categories.slice(1)" :key="cat" :value="cat">
                {{ cat }}
              </option>
            </select>
          </div>
          <p class="error-msg" v-if="publishError">{{ publishError }}</p>
          <p class="success-msg" v-if="publishSuccess">{{ publishSuccess }}</p>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="closePublishModal">取消</button>
          <button class="btn-submit" @click="handlePublish" :disabled="publishing">
            {{ publishing ? "发布中..." : "发布帖子" }}
          </button>
        </div>
      </div>
    </div>

    <div class="modal-overlay" v-if="showDetailModal" @click.self="closeDetail">
      <div class="modal-content detail-modal" v-if="detailPost">
        <div class="modal-header">
          <h2>{{ detailPost.title }}</h2>
          <button class="modal-close" @click="closeDetail">✕</button>
        </div>
        <div class="modal-body">
          <div class="detail-author">
            <span class="author-avatar">{{ detailPost.authorName?.charAt(0) || "匿" }}</span>
            <div class="detail-author-info">
              <span class="author-name">{{ detailPost.authorName || "匿名用户" }}</span>
              <span class="time-text">{{ formatTime(detailPost.createdAt) }}</span>
            </div>
            <span class="category-tag" :style="{ background: categoryColor(detailPost.category) }">
              {{ detailPost.category }}
            </span>
          </div>
          <div class="detail-content">
            <p>{{ detailPost.content }}</p>
          </div>

          <div class="comment-section">
            <div class="comment-input-box">
              <textarea
                ref="commentTextareaRef"
                v-model="commentInput"
                class="comment-textarea"
                placeholder="写下你的评论..."
                rows="2"
                maxlength="500"
              ></textarea>
              <div class="comment-input-footer">
                <span class="comment-count">{{ commentInput.length }}/500</span>
                <button
                  class="btn-submit-comment"
                  @click="handlePublishComment"
                  :disabled="!commentInput.trim() || commentSubmitting"
                >
                  {{ commentSubmitting ? "发送中..." : "发表评论" }}
                </button>
              </div>
            </div>

            <div class="comment-list">
              <div class="comment-list-title">全部评论 ({{ comments.length }})</div>
              <div v-if="comments.length === 0" class="comment-empty">
                暂无评论，快来抢沙发吧~
              </div>
              <div class="comment-item" v-for="c in comments" :key="c.id">
                <div class="comment-avatar">{{ c.username?.charAt(0) || "匿" }}</div>
                <div class="comment-body">
                  <div class="comment-meta">
                    <span class="comment-user">{{ c.username || "匿名用户" }}</span>
                    <span class="comment-time">{{ formatTime(c.createdAt) }}</span>
                  </div>
                  <div class="comment-text">{{ c.content }}</div>
                </div>
                <button
                  v-if="c.userId === userStore.userInfo?.id || userStore.userInfo?.role === 'admin'"
                  class="comment-del"
                  @click="handleDeleteComment(c)"
                >
                  删除
                </button>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <div class="detail-actions">
            <button class="action-btn" :class="{ liked: detailPost.liked }" @click="handleLike(detailPost)">
              <span>❤️</span>
              <span>{{ detailPost.likeCount || 0 }}</span>
            </button>
            <button class="action-btn comment-btn" @click="focusCommentInput()">
              <span>💬</span>
              <span>{{ detailPost.commentCount || 0 }}</span>
            </button>
          </div>
          <button
            v-if="detailPost.authorId === userStore.userInfo?.id || userStore.userInfo?.role === 'admin'"
            class="btn-delete"
            @click="handleDelete(detailPost)"
          >
            删除
          </button>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.page-container {
  padding: 60px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 30px;
}

.page-header h1 {
  margin: 0;
  color: #E6EDF3;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.retry-btn {
  padding: 6px 16px;
  background: #4D6BFE;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.retry-btn:hover {
  background: #3D5BEE;
}

.publish-btn {
  padding: 8px 20px;
  background: #3FB950;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: background 0.2s;
}

.publish-btn:hover {
  background: #2ea043;
}

.filter-bar {
  margin-bottom: 20px;
}

.search-box {
  display: flex;
  align-items: center;
  max-width: 420px;
  margin-bottom: 16px;
  background: #161B22;
  border: 1px solid #30363D;
  border-radius: 25px;
  padding: 0 16px;
  transition: border-color 0.2s;
}

.search-box:focus-within {
  border-color: #4D6BFE;
}

.search-icon {
  font-size: 16px;
  margin-right: 8px;
  flex-shrink: 0;
}

.search-input {
  flex: 1;
  border: none;
  background: transparent;
  padding: 10px 0;
  font-size: 14px;
  color: #E6EDF3;
  outline: none;
}

.search-input::placeholder {
  color: #6E7681;
}

.clear-icon {
  font-size: 14px;
  color: #8B949E;
  cursor: pointer;
  padding: 4px;
  flex-shrink: 0;
  transition: color 0.2s;
}

.clear-icon:hover {
  color: #F85149;
}

.category-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.category-btn {
  padding: 6px 18px;
  border: 1px solid #30363D;
  border-radius: 20px;
  background: #161B22;
  color: #8B949E;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.category-btn:hover {
  border-color: #4D6BFE;
  color: #4D6BFE;
}

.category-btn.active {
  background: #4D6BFE;
  border-color: #4D6BFE;
  color: #fff;
}

.result-info {
  margin-bottom: 20px;
  font-size: 13px;
  color: #8B949E;
}

.result-info .count {
  color: #4D6BFE;
  font-weight: bold;
  font-size: 15px;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.post-card {
  background: #161B22;
  border: 1px solid #30363D;
  border-radius: 12px;
  padding: 24px;
  cursor: pointer;
  transition: box-shadow 0.2s, transform 0.2s, background 0.2s;
}

.post-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.4);
  transform: translateY(-2px);
  background: #1C2333;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.author-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #4D6BFE;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 15px;
  flex-shrink: 0;
}

.author-name {
  font-size: 14px;
  color: #E6EDF3;
  font-weight: 500;
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 10px;
}

.category-tag {
  padding: 2px 10px;
  border-radius: 10px;
  color: white;
  font-size: 12px;
  font-weight: 500;
}

.time-text {
  font-size: 12px;
  color: #6E7681;
}

.card-body {
  margin-bottom: 14px;
}

.card-title {
  font-size: 17px;
  color: #E6EDF3;
  margin: 0 0 8px 0;
}

.card-content {
  font-size: 14px;
  color: #8B949E;
  margin: 0;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  align-items: center;
  gap: 20px;
  padding-top: 12px;
  border-top: 1px solid #30363D;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  border: none;
  background: #1C2333;
  border-radius: 16px;
  cursor: pointer;
  font-size: 13px;
  color: #8B949E;
  transition: all 0.2s;
}

.action-btn:hover {
  background: rgba(248, 81, 73, 0.15);
  color: #F85149;
}

.action-btn.liked {
  background: rgba(248, 81, 73, 0.15);
  color: #F85149;
}

.comment-btn {
  cursor: pointer;
}

.comment-btn:hover {
  background: rgba(77, 107, 254, 0.15);
  color: #4D6BFE;
}

.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-card {
  background: #161B22;
  border: 1px solid #30363D;
  border-radius: 12px;
  padding: 24px;
}

.skeleton-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.skeleton-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #1C2333;
  animation: shimmer 1.5s infinite;
}

.skeleton-line {
  height: 14px;
  border-radius: 4px;
  background: #1C2333;
  animation: shimmer 1.5s infinite;
}

.skeleton-name {
  width: 80px;
}

.skeleton-title {
  width: 60%;
  margin-bottom: 10px;
  height: 18px;
}

.skeleton-content {
  width: 90%;
  height: 14px;
}

@keyframes shimmer {
  0% { opacity: 1; }
  50% { opacity: 0.4; }
  100% { opacity: 1; }
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #8B949E;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.empty-hint {
  font-size: 13px;
  color: #6E7681;
}

.go-publish-btn {
  margin-top: 16px;
  padding: 10px 24px;
  background: #4D6BFE;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.go-publish-btn:hover {
  background: #3D5BEE;
}

.error-state {
  text-align: center;
  padding: 60px;
  color: #F85149;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: #161B22;
  border: 1px solid #30363D;
  border-radius: 16px;
  width: 560px;
  max-height: 80vh;
  overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid #30363D;
}

.modal-header h2 {
  margin: 0;
  font-size: 18px;
  color: #E6EDF3;
}

.modal-close {
  width: 32px;
  height: 32px;
  border: none;
  background: #1C2333;
  border-radius: 50%;
  font-size: 14px;
  color: #8B949E;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.modal-close:hover {
  background: #F85149;
  color: white;
}

.modal-body {
  padding: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #E6EDF3;
  font-weight: 500;
}

.required {
  color: #F85149;
}

.form-group input,
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #30363D;
  border-radius: 8px;
  font-size: 14px;
  color: #E6EDF3;
  outline: none;
  transition: border-color 0.2s;
  box-sizing: border-box;
  background: #0D1117;
}

.form-group input:focus,
.form-group textarea:focus,
.form-group select:focus {
  border-color: #4D6BFE;
}

.form-group input::placeholder,
.form-group textarea::placeholder {
  color: #6E7681;
}

.form-group textarea {
  resize: vertical;
  font-family: inherit;
}

.form-group select {
  color: #E6EDF3;
}

.form-group select option {
  background: #161B22;
  color: #E6EDF3;
}

.error-msg {
  color: #F85149;
  font-size: 13px;
  margin: 0;
}

.success-msg {
  color: #3FB950;
  font-size: 13px;
  margin: 0;
}

.modal-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid #30363D;
}

.btn-cancel {
  padding: 8px 20px;
  background: #1C2333;
  border: 1px solid #30363D;
  border-radius: 6px;
  color: #8B949E;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-cancel:hover {
  background: #30363D;
}

.btn-submit {
  padding: 8px 20px;
  background: #4D6BFE;
  border: none;
  border-radius: 6px;
  color: white;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-submit:hover {
  background: #3D5BEE;
}

.btn-submit:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-delete {
  padding: 6px 16px;
  background: #F85149;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 13px;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-delete:hover {
  background: #da3633;
}

.detail-modal {
  width: 600px;
}

.detail-author {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.detail-author-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex: 1;
}

.detail-author-info .author-name {
  font-size: 15px;
  font-weight: 500;
}

.detail-content {
  font-size: 15px;
  color: #8B949E;
  line-height: 1.8;
  white-space: pre-wrap;
}

.detail-actions {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-right: auto;
}

.comment-section {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #30363D;
}

.comment-input-box {
  margin-bottom: 20px;
}

.comment-textarea {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #30363D;
  border-radius: 8px;
  font-size: 14px;
  color: #E6EDF3;
  outline: none;
  transition: border-color 0.2s;
  box-sizing: border-box;
  background: #0D1117;
  resize: vertical;
  font-family: inherit;
}

.comment-textarea:focus {
  border-color: #4D6BFE;
}

.comment-textarea::placeholder {
  color: #6E7681;
}

.comment-input-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.comment-count {
  font-size: 12px;
  color: #6E7681;
}

.btn-submit-comment {
  padding: 6px 18px;
  background: #4D6BFE;
  border: none;
  border-radius: 6px;
  color: white;
  font-size: 13px;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-submit-comment:hover:not(:disabled) {
  background: #3D5BEE;
}

.btn-submit-comment:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.comment-list-title {
  font-size: 14px;
  font-weight: 500;
  color: #E6EDF3;
  margin-bottom: 12px;
}

.comment-empty {
  text-align: center;
  padding: 24px;
  color: #6E7681;
  font-size: 13px;
}

.comment-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px 0;
  border-bottom: 1px solid #21262D;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #4D6BFE;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 13px;
  flex-shrink: 0;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 4px;
}

.comment-user {
  font-size: 13px;
  color: #E6EDF3;
  font-weight: 500;
}

.comment-time {
  font-size: 12px;
  color: #6E7681;
}

.comment-text {
  font-size: 14px;
  color: #C9D1D9;
  line-height: 1.6;
  word-break: break-word;
}

.comment-del {
  padding: 4px 10px;
  background: transparent;
  border: 1px solid #30363D;
  border-radius: 4px;
  color: #8B949E;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
  flex-shrink: 0;
}

.comment-del:hover {
  background: rgba(248, 81, 73, 0.15);
  border-color: #F85149;
  color: #F85149;
}
</style>
