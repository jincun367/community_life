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
    "好物分享": "#f2994a",
    "失物招领": "#e5675c",
    "闲聊专区": "#7fb3e8",
    "学习交流": "#3ec6a5",
    "活动通知": "#c79be8",
    "求助问答": "#e8b04a",
  };
  return map[cat] || "#9aa7b8";
};

onMounted(() => {
  loadPosts();
});
</script>

<template>
  <section class="page page--narrow">
    <div class="page-head">
      <div>
        <h1 class="page-title">社交圈</h1>
        <p class="page-sub">街坊夜话，分享此刻的校园与社区。</p>
      </div>
      <div class="head-actions">
        <button type="button" class="btn btn-ghost btn-sm" v-if="error" @click="loadPosts">
          重新加载
        </button>
        <button type="button" class="btn btn-primary" @click="openPublishModal">发布帖子</button>
      </div>
    </div>

    <template v-if="!loading && !error && posts.length > 0">
      <div class="filter-bar">
        <div class="search-box">
          <svg class="search-icon" viewBox="0 0 24 24" width="16" height="16" aria-hidden="true">
            <circle cx="11" cy="11" r="7" fill="none" stroke="currentColor" stroke-width="2" />
            <path d="m20 20-3.5-3.5" stroke="currentColor" stroke-width="2" stroke-linecap="round" />
          </svg>
          <input
            v-model="searchKeyword"
            type="text"
            placeholder="搜索帖子标题或内容..."
            aria-label="搜索帖子"
          />
          <button
            v-if="searchKeyword"
            type="button"
            class="clear-search"
            aria-label="清空搜索"
            @click="clearSearch"
          >
            ✕
          </button>
        </div>
        <div class="chip-row" role="group" aria-label="帖子分类">
          <button
            v-for="cat in categories"
            :key="cat"
            type="button"
            class="chip"
            :class="{ active: activeCategory === cat }"
            @click="selectCategory(cat)"
          >
            {{ cat }}
          </button>
        </div>
      </div>

      <p class="result-info">
        共 <span class="count">{{ filteredPosts.length }}</span> 条帖子
        <span v-if="activeCategory !== '全部' || searchKeyword">（已筛选）</span>
      </p>
    </template>

    <div class="post-list" v-if="!loading && !error && filteredPosts.length > 0">
      <article
        class="post-card"
        v-for="post in filteredPosts"
        :key="post.id"
        tabindex="0"
        role="button"
        @click="openDetail(post)"
        @keydown.enter="openDetail(post)"
      >
        <span class="author-avatar">{{ post.authorName?.charAt(0) || "匿" }}</span>
        <div class="post-main">
          <div class="card-header">
            <div class="card-meta">
              <span class="author-name">{{ post.authorName || "匿名用户" }}</span>
              <span class="time-text">{{ formatTime(post.createdAt) }}</span>
            </div>
            <span
              v-if="post.category"
              class="category-tag"
              :style="{ background: categoryColor(post.category) }"
            >
              {{ post.category }}
            </span>
          </div>
          <h3 class="card-title">{{ post.title }}</h3>
          <p class="card-content">{{ post.content }}</p>
          <div class="card-footer">
            <button
              type="button"
              class="action-btn like-btn"
              :class="{ liked: post.liked }"
              :aria-pressed="!!post.liked"
              @click.stop="handleLike(post)"
            >
              <span aria-hidden="true">❤️</span>
              <span>{{ post.likeCount || 0 }}</span>
            </button>
            <button
              type="button"
              class="action-btn comment-btn"
              @click.stop="openDetail(post); focusCommentInput()"
            >
              <span aria-hidden="true">💬</span>
              <span>{{ post.commentCount || 0 }}</span>
            </button>
            <button
              v-if="post.authorId === userStore.userInfo?.id || userStore.userInfo?.role === 'admin'"
              type="button"
              class="btn btn-danger btn-sm btn-delete"
              @click.stop="handleDelete(post)"
            >
              删除
            </button>
          </div>
        </div>
      </article>
    </div>

    <div class="post-list" v-if="loading" aria-hidden="true">
      <div class="skeleton-card" v-for="n in 4" :key="n">
        <div class="skeleton skeleton-avatar"></div>
        <div class="skeleton-body">
          <div class="skeleton skeleton-line skeleton-name"></div>
          <div class="skeleton skeleton-line skeleton-title"></div>
          <div class="skeleton skeleton-line skeleton-content"></div>
        </div>
      </div>
    </div>

    <div class="state" v-if="!loading && !error && posts.length === 0">
      <p class="state-title">广场上还很安静</p>
      <p class="state-desc">发第一条帖子，和街坊们打个招呼。</p>
      <button type="button" class="btn btn-primary" @click="openPublishModal">发布帖子</button>
    </div>

    <div class="state" v-if="!loading && !error && posts.length > 0 && filteredPosts.length === 0">
      <p class="state-title">没有找到匹配的帖子</p>
      <p class="state-desc">换个关键词，或切回「全部」分类看看。</p>
      <button type="button" class="btn btn-ghost" @click="clearSearch(); selectCategory('全部')">
        清除筛选
      </button>
    </div>

    <div class="state" v-if="!loading && error">
      <p class="state-title error-title">{{ error }}</p>
      <p class="state-desc">检查一下网络或后端服务，再试一次。</p>
      <button type="button" class="btn btn-primary" @click="loadPosts">重新加载</button>
    </div>

    <!-- 发布帖子 -->
    <div class="modal-backdrop" v-if="showPublishModal" @click.self="closePublishModal">
      <div class="modal-panel" role="dialog" aria-modal="true" aria-label="发布帖子">
        <div class="modal-head">
          <h2>发布帖子</h2>
          <button type="button" class="modal-close" aria-label="关闭" @click="closePublishModal">✕</button>
        </div>
        <div class="modal-body">
          <div class="form-field">
            <label>帖子标题 <span class="req">*</span></label>
            <input
              v-model="publishForm.title"
              type="text"
              class="control"
              placeholder="起个吸引街坊的标题"
              maxlength="200"
            />
          </div>
          <div class="form-field">
            <label>帖子内容</label>
            <textarea
              v-model="publishForm.content"
              class="control"
              placeholder="分享你的想法..."
              rows="5"
            ></textarea>
          </div>
          <div class="form-field">
            <label>帖子分类</label>
            <select v-model="publishForm.category" class="control">
              <option value="">请选择分类</option>
              <option v-for="cat in categories.slice(1)" :key="cat" :value="cat">
                {{ cat }}
              </option>
            </select>
          </div>
          <p class="note note-error" v-if="publishError">{{ publishError }}</p>
          <p class="note note-success" v-if="publishSuccess">{{ publishSuccess }}</p>
        </div>
        <div class="modal-foot">
          <button type="button" class="btn btn-ghost" @click="closePublishModal">取消</button>
          <button type="button" class="btn btn-primary" @click="handlePublish" :disabled="publishing">
            {{ publishing ? "发布中..." : "发布帖子" }}
          </button>
        </div>
      </div>
    </div>

    <!-- 帖子详情 -->
    <div class="modal-backdrop" v-if="showDetailModal" @click.self="closeDetail">
      <div class="modal-panel detail-modal" role="dialog" aria-modal="true" aria-label="帖子详情" v-if="detailPost">
        <div class="modal-head">
          <h2>{{ detailPost.title }}</h2>
          <button type="button" class="modal-close" aria-label="关闭" @click="closeDetail">✕</button>
        </div>
        <div class="modal-body">
          <div class="detail-author">
            <span class="author-avatar">{{ detailPost.authorName?.charAt(0) || "匿" }}</span>
            <div class="detail-author-info">
              <span class="author-name">{{ detailPost.authorName || "匿名用户" }}</span>
              <span class="time-text">{{ formatTime(detailPost.createdAt) }}</span>
            </div>
            <span
              v-if="detailPost.category"
              class="category-tag"
              :style="{ background: categoryColor(detailPost.category) }"
            >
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
                class="control comment-textarea"
                placeholder="写下你的评论..."
                rows="2"
                maxlength="500"
              ></textarea>
              <div class="comment-input-footer">
                <span class="comment-count">{{ commentInput.length }}/500</span>
                <button
                  type="button"
                  class="btn btn-primary btn-sm"
                  @click="handlePublishComment"
                  :disabled="!commentInput.trim() || commentSubmitting"
                >
                  {{ commentSubmitting ? "发送中..." : "发表评论" }}
                </button>
              </div>
            </div>

            <div class="comment-list">
              <div class="comment-list-title">全部评论（{{ comments.length }}）</div>
              <div v-if="comments.length === 0" class="comment-empty">
                还没有评论，来说说你的看法。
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
                  type="button"
                  class="comment-del"
                  @click="handleDeleteComment(c)"
                >
                  删除
                </button>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-foot">
          <div class="detail-actions">
            <button
              type="button"
              class="action-btn like-btn"
              :class="{ liked: detailPost.liked }"
              :aria-pressed="!!detailPost.liked"
              @click="handleLike(detailPost)"
            >
              <span aria-hidden="true">❤️</span>
              <span>{{ detailPost.likeCount || 0 }}</span>
            </button>
            <button type="button" class="action-btn comment-btn" @click="focusCommentInput()">
              <span aria-hidden="true">💬</span>
              <span>{{ detailPost.commentCount || 0 }}</span>
            </button>
          </div>
          <button
            v-if="detailPost.authorId === userStore.userInfo?.id || userStore.userInfo?.role === 'admin'"
            type="button"
            class="btn btn-danger btn-sm"
            @click="handleDelete(detailPost)"
          >
            删除帖子
          </button>
          <button type="button" class="btn btn-ghost" @click="closeDetail">关闭</button>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.head-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-bar {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-bottom: 18px;
}

.search-icon {
  flex-shrink: 0;
  font-size: 14px;
  opacity: 0.8;
}

.result-info {
  margin-bottom: 18px;
  font-size: 13px;
  color: var(--muted);
}

.result-info .count {
  color: var(--orange-bright);
  font-weight: 700;
  font-size: 15px;
  font-variant-numeric: tabular-nums;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.post-card {
  display: flex;
  gap: 16px;
  padding: 22px 24px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: border-color 0.15s ease, background-color 0.15s ease;
}

.post-card:hover,
.post-card:focus-visible {
  border-color: var(--line-strong);
  background: var(--surface-2);
}

.author-avatar {
  width: 40px;
  height: 40px;
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: var(--orange-soft);
  border: 1px solid rgba(242, 153, 74, 0.4);
  color: var(--orange-bright);
  font-size: 15px;
  font-weight: 700;
}

.post-main {
  flex: 1;
  min-width: 0;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
}

.card-meta {
  display: flex;
  align-items: baseline;
  gap: 10px;
  min-width: 0;
}

.author-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.time-text {
  font-size: 12px;
  color: var(--faint);
  white-space: nowrap;
}

.category-tag {
  padding: 2px 10px;
  border-radius: 6px;
  color: #0e1420;
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
  flex-shrink: 0;
}

.card-title {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 700;
  color: var(--text);
  margin-bottom: 6px;
}

.card-content {
  font-size: 14px;
  color: var(--muted);
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  white-space: pre-wrap;
  word-break: break-word;
}

.card-footer {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid var(--line);
}

.action-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 4px 12px;
  background: transparent;
  border: 1px solid var(--line);
  border-radius: 999px;
  color: var(--muted);
  font-size: 13px;
  font-variant-numeric: tabular-nums;
  transition: color 0.15s ease, background-color 0.15s ease, border-color 0.15s ease;
}

.like-btn:hover,
.like-btn.liked {
  color: var(--orange-bright);
  background: var(--orange-soft);
  border-color: rgba(242, 153, 74, 0.4);
}

.comment-btn:hover {
  color: var(--teal);
  background: var(--teal-soft);
  border-color: rgba(62, 198, 165, 0.4);
}

.btn-delete {
  margin-left: auto;
}

.skeleton-card {
  display: flex;
  gap: 16px;
  padding: 22px 24px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
}

.skeleton-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  flex-shrink: 0;
}

.skeleton-body {
  flex: 1;
}

.skeleton-line {
  height: 14px;
  margin-bottom: 10px;
}

.skeleton-name {
  width: 100px;
}

.skeleton-title {
  width: 60%;
  height: 18px;
}

.skeleton-content {
  width: 92%;
  margin-bottom: 0;
}

.error-title {
  color: var(--red);
}

/* 详情弹窗 */
.detail-modal {
  width: min(620px, 100%);
}

.detail-author {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
}

.detail-author-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex: 1;
  min-width: 0;
}

.detail-content {
  padding: 16px 18px;
  background: var(--well);
  border-radius: 10px;
  font-size: 15px;
  color: var(--text);
  line-height: 1.85;
  white-space: pre-wrap;
  word-break: break-word;
}

.comment-section {
  margin-top: 22px;
  padding-top: 20px;
  border-top: 1px solid var(--line);
}

.comment-input-box {
  margin-bottom: 20px;
}

.comment-textarea {
  min-height: 70px;
}

.comment-input-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.comment-count {
  font-size: 12px;
  color: var(--faint);
  font-variant-numeric: tabular-nums;
}

.comment-list-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
  margin-bottom: 10px;
}

.comment-empty {
  padding: 22px;
  text-align: center;
  color: var(--faint);
  font-size: 13px;
}

.comment-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px 0;
  border-bottom: 1px solid var(--line);
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-avatar {
  width: 30px;
  height: 30px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--teal-soft);
  border: 1px solid rgba(62, 198, 165, 0.35);
  color: var(--teal);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-meta {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 2px;
}

.comment-user {
  font-size: 13px;
  font-weight: 600;
  color: var(--text);
}

.comment-time {
  font-size: 12px;
  color: var(--faint);
}

.comment-text {
  font-size: 14px;
  color: var(--muted);
  line-height: 1.65;
  word-break: break-word;
  white-space: pre-wrap;
}

.comment-del {
  flex-shrink: 0;
  padding: 3px 10px;
  background: transparent;
  border: 1px solid var(--line);
  border-radius: 6px;
  color: var(--faint);
  font-size: 12px;
  transition: color 0.15s ease, background-color 0.15s ease, border-color 0.15s ease;
}

.comment-del:hover {
  background: var(--red-soft);
  border-color: rgba(229, 103, 92, 0.4);
  color: var(--red);
}

.detail-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-right: auto;
}

@media (max-width: 600px) {
  .post-card {
    padding: 18px 16px;
    gap: 12px;
  }

  .search-box {
    max-width: none;
  }

  .detail-actions {
    margin-right: 0;
    width: 100%;
  }

  .modal-foot {
    flex-wrap: wrap;
  }
}
</style>
