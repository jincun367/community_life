<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from "vue";
import {
  publishDispute,
  getDisputeList,
  getDisputeDetail,
  voteDispute,
  deleteDispute,
} from "@/untils/DisputeRequest";
import { useUserStore } from "@/stores/user";

const userStore = useUserStore();
const activeTab = ref("voting");
const disputes = ref([]);
const loading = ref(false);
const errorMsg = ref("");

const showPublishModal = ref(false);
const publishForm = ref({
  title: "",
  description: "",
  optionA: "",
  optionB: "",
});
const publishError = ref("");
const publishSuccess = ref("");
const publishing = ref(false);

const showDetailModal = ref(false);
const detailData = ref(null);
const detailLoading = ref(false);
const voteError = ref("");
const voteSuccess = ref("");
const voting = ref(false);

const countdownTimers = ref({});

const tabs = [
  { key: "voting", label: "投票中" },
  { key: "resolved", label: "已裁决" },
];

const filteredDisputes = computed(() => {
  if (activeTab.value === "voting") {
    return disputes.value.filter((d) => d.status === "投票中");
  }
  return disputes.value.filter((d) => d.status === "已裁决");
});

const loadDisputes = async () => {
  loading.value = true;
  errorMsg.value = "";
  try {
    const res = await getDisputeList();
    if (res.code === 200) {
      disputes.value = res.data || [];
    } else {
      errorMsg.value = res.msg || "加载失败";
    }
  } catch {
    errorMsg.value = "网络错误，请稍后重试";
  } finally {
    loading.value = false;
  }
};

const openPublishModal = () => {
  publishForm.value = { title: "", description: "", optionA: "", optionB: "" };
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
    publishError.value = "请输入案件标题";
    return;
  }
  if (!publishForm.value.optionA.trim()) {
    publishError.value = "请输入选项A";
    return;
  }
  if (!publishForm.value.optionB.trim()) {
    publishError.value = "请输入选项B";
    return;
  }

  publishing.value = true;
  try {
    const res = await publishDispute(publishForm.value);
    if (res.code === 200) {
      publishSuccess.value = "发布成功！";
      setTimeout(() => {
        closePublishModal();
        loadDisputes();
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

const openDetail = async (dispute) => {
  showDetailModal.value = true;
  detailLoading.value = true;
  detailData.value = null;
  voteError.value = "";
  voteSuccess.value = "";

  try {
    const res = await getDisputeDetail(dispute.id);
    if (res.code === 200) {
      detailData.value = res.data;
    }
  } catch {
    voteError.value = "加载详情失败";
  } finally {
    detailLoading.value = false;
  }
};

const closeDetail = () => {
  showDetailModal.value = false;
  detailData.value = null;
};

const handleVote = async (choice) => {
  if (!detailData.value) return;
  voteError.value = "";
  voteSuccess.value = "";
  voting.value = true;

  try {
    const res = await voteDispute({
      disputeId: String(detailData.value.dispute.id),
      choice: choice,
    });
    if (res.code === 200) {
      voteSuccess.value = "投票成功！";
      const refresh = await getDisputeDetail(detailData.value.dispute.id);
      if (refresh.code === 200) {
        detailData.value = refresh.data;
      }
      loadDisputes();
    } else {
      voteError.value = res.msg || "投票失败";
    }
  } catch {
    voteError.value = "网络错误，请稍后重试";
  } finally {
    voting.value = false;
  }
};

const getVotePercent = (countA, countB) => {
  const total = countA + countB;
  if (total === 0) return { a: 0, b: 0 };
  return {
    a: Math.round((countA / total) * 100),
    b: Math.round((countB / total) * 100),
  };
};

const getTimeRemaining = (deadline) => {
  if (!deadline) return "";
  const now = new Date();
  const end = new Date(deadline);
  const diff = end - now;
  if (diff <= 0) return "已截止";
  const hours = Math.floor(diff / (1000 * 60 * 60));
  const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
  if (hours > 0) return `剩余 ${hours} 小时 ${minutes} 分钟`;
  return `剩余 ${minutes} 分钟`;
};

const formatDate = (dateStr) => {
  if (!dateStr) return "";
  const d = new Date(dateStr);
  const month = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  const hour = String(d.getHours()).padStart(2, "0");
  const minute = String(d.getMinutes()).padStart(2, "0");
  return `${month}-${day} ${hour}:${minute}`;
};

const getResultText = (result) => {
  if (!result) return "";
  if (result === "A获胜") return "选项A获胜";
  if (result === "B获胜") return "选项B获胜";
  return "平局";
};

const getResultClass = (result) => {
  if (result === "A获胜") return "winner-a";
  if (result === "B获胜") return "winner-b";
  return "winner-draw";
};

onMounted(() => {
  loadDisputes();
});

const handleDelete = async (dispute) => {
  if (!confirm("确定要删除这个案件吗？")) return;
  try {
    const res = await deleteDispute(dispute.id);
    if (res.code === 200) {
      disputes.value = disputes.value.filter((d) => d.id !== dispute.id);
      if (showDetailModal.value && detailData.value?.dispute?.id === dispute.id) {
        closeDetail();
      }
    } else {
      alert(res.msg || "删除失败");
    }
  } catch {
    alert("网络错误，请稍后重试");
  }
};

onBeforeUnmount(() => {
  Object.values(countdownTimers.value).forEach(clearInterval);
});
</script>

<template>
  <section class="page page--narrow">
    <div class="page-head">
      <div>
        <h1 class="page-title">正义法庭</h1>
        <p class="page-sub">把纠纷摆上桌面，由街坊公开投票。24 小时后自动裁决。</p>
      </div>
      <button type="button" class="btn btn-primary" @click="openPublishModal">发起纠纷</button>
    </div>

    <div class="tab-bar" role="tablist" aria-label="案件状态">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        type="button"
        role="tab"
        class="tab-btn"
        :class="{ active: activeTab === tab.key }"
        :aria-selected="activeTab === tab.key"
        @click="activeTab = tab.key"
      >
        {{ tab.label }}
      </button>
    </div>

    <div class="dispute-list" v-if="!loading && !errorMsg && filteredDisputes.length > 0">
      <article
        class="dispute-card"
        v-for="dispute in filteredDisputes"
        :key="dispute.id"
        tabindex="0"
        role="button"
        @click="openDetail(dispute)"
        @keydown.enter="openDetail(dispute)"
      >
        <span v-if="dispute.status === '已裁决'" class="stamp" aria-hidden="true">已裁决</span>
        <div class="card-header">
          <h3 class="card-title">{{ dispute.title }}</h3>
          <span class="card-status" :class="dispute.status === '已裁决' ? 'resolved' : 'voting'">
            {{ dispute.status }}
          </span>
        </div>
        <p class="card-desc">{{ dispute.description || "发起人未填写详细描述" }}</p>
        <div class="card-options">
          <span class="option-tag option-a"><b>A</b> {{ dispute.optionA }}</span>
          <span class="vs">对决</span>
          <span class="option-tag option-b"><b>B</b> {{ dispute.optionB }}</span>
        </div>
        <div class="card-footer">
          <span class="card-time">{{ formatDate(dispute.createdAt) }}</span>
          <span v-if="dispute.status === '投票中'" class="deadline">
            {{ getTimeRemaining(dispute.voteDeadline) }}
          </span>
          <span v-else class="result-tag" :class="getResultClass(dispute.result)">
            {{ getResultText(dispute.result) }}
          </span>
          <button
            v-if="userStore.userInfo?.role === 'admin' || dispute.creatorId === userStore.userInfo?.id"
            type="button"
            class="btn btn-danger btn-sm btn-delete"
            @click.stop="handleDelete(dispute)"
          >
            删除
          </button>
        </div>
      </article>
    </div>

    <div class="dispute-list" v-if="loading" aria-hidden="true">
      <div class="skeleton-card" v-for="n in 3" :key="n">
        <div class="skeleton skeleton-line skeleton-title"></div>
        <div class="skeleton skeleton-line skeleton-desc"></div>
        <div class="skeleton skeleton-line skeleton-short"></div>
      </div>
    </div>

    <div class="state" v-if="!loading && !errorMsg && filteredDisputes.length === 0">
      <p class="state-title" v-if="activeTab === 'voting'">公示栏里还没有进行中的案件</p>
      <p class="state-title" v-else>还没有已裁决的案件</p>
      <p class="state-desc" v-if="activeTab === 'voting'">
        遇到说不清的事？发上来让街坊们评评理。
      </p>
      <p class="state-desc" v-else>投票截止后，结果会出现在这里。</p>
      <button
        v-if="activeTab === 'voting'"
        type="button"
        class="btn btn-primary"
        @click="openPublishModal"
      >
        发起纠纷
      </button>
    </div>

    <div class="state" v-if="!loading && errorMsg">
      <p class="state-title error-title">{{ errorMsg }}</p>
      <p class="state-desc">检查一下网络或后端服务，再试一次。</p>
      <button type="button" class="btn btn-primary" @click="loadDisputes">重新加载</button>
    </div>

    <!-- 发起纠纷 -->
    <div class="modal-backdrop" v-if="showPublishModal" @click.self="closePublishModal">
      <div class="modal-panel" role="dialog" aria-modal="true" aria-label="发起纠纷">
        <div class="modal-head">
          <h2>发起纠纷</h2>
          <button type="button" class="modal-close" aria-label="关闭" @click="closePublishModal">✕</button>
        </div>
        <div class="modal-body">
          <p class="publish-hint">发布后进入 24 小时公开投票，到期按票数自动裁决。</p>
          <div class="form-field">
            <label>案件标题 <span class="req">*</span></label>
            <input
              v-model="publishForm.title"
              type="text"
              class="control"
              placeholder="用一句话说清纠纷"
              maxlength="200"
            />
          </div>
          <div class="form-field">
            <label>案件描述</label>
            <textarea
              v-model="publishForm.description"
              class="control"
              placeholder="交代一下来龙去脉，方便街坊判断"
              rows="4"
            ></textarea>
          </div>
          <div class="form-field">
            <label>选项 A <span class="req">*</span></label>
            <input
              v-model="publishForm.optionA"
              type="text"
              class="control"
              placeholder="例如：支持买家，退货退款"
              maxlength="200"
            />
          </div>
          <div class="form-field">
            <label>选项 B <span class="req">*</span></label>
            <input
              v-model="publishForm.optionB"
              type="text"
              class="control"
              placeholder="例如：支持卖家，驳回退款"
              maxlength="200"
            />
          </div>
          <p class="note note-error" v-if="publishError">{{ publishError }}</p>
          <p class="note note-success" v-if="publishSuccess">{{ publishSuccess }}</p>
        </div>
        <div class="modal-foot">
          <button type="button" class="btn btn-ghost" @click="closePublishModal">取消</button>
          <button type="button" class="btn btn-primary" :disabled="publishing" @click="handlePublish">
            {{ publishing ? "发布中..." : "发布纠纷" }}
          </button>
        </div>
      </div>
    </div>

    <!-- 案件详情 -->
    <div class="modal-backdrop" v-if="showDetailModal" @click.self="closeDetail">
      <div class="modal-panel detail-modal" role="dialog" aria-modal="true" aria-label="案件详情">
        <div v-if="detailLoading" class="detail-loading">加载中...</div>
        <template v-else-if="detailData">
          <div class="modal-head">
            <h2>{{ detailData.dispute.title }}</h2>
            <button type="button" class="modal-close" aria-label="关闭" @click="closeDetail">✕</button>
          </div>
          <div class="modal-body">
            <p class="detail-desc">{{ detailData.dispute.description || "发起人未填写详细描述" }}</p>
            <div class="detail-meta">
              <span>
                状态：
                <span
                  class="status-badge"
                  :class="detailData.dispute.status === '已裁决' ? 'resolved' : 'voting'"
                >
                  {{ detailData.dispute.status }}
                </span>
              </span>
              <span v-if="detailData.dispute.status === '投票中'" class="deadline">
                {{ getTimeRemaining(detailData.dispute.voteDeadline) }}
              </span>
              <span v-else class="result-badge" :class="getResultClass(detailData.dispute.result)">
                {{ getResultText(detailData.dispute.result) }}
              </span>
              <span class="detail-time">创建于 {{ formatDate(detailData.dispute.createdAt) }}</span>
            </div>

            <div class="vote-section">
              <div class="vote-bar-group">
                <div class="vote-label">
                  <span class="option-a-label">A · {{ detailData.dispute.optionA }}</span>
                  <span class="vote-count">{{ detailData.countA }} 票</span>
                </div>
                <div class="progress-bar">
                  <div
                    class="progress-fill progress-a"
                    :style="{ width: getVotePercent(detailData.countA, detailData.countB).a + '%' }"
                  ></div>
                </div>
              </div>
              <div class="vote-bar-group">
                <div class="vote-label">
                  <span class="option-b-label">B · {{ detailData.dispute.optionB }}</span>
                  <span class="vote-count">{{ detailData.countB }} 票</span>
                </div>
                <div class="progress-bar">
                  <div
                    class="progress-fill progress-b"
                    :style="{ width: getVotePercent(detailData.countA, detailData.countB).b + '%' }"
                  ></div>
                </div>
              </div>
            </div>

            <div v-if="detailData.dispute.status === '投票中' && !detailData.isCreator" class="vote-actions">
              <button
                type="button"
                class="vote-btn vote-btn-a"
                :disabled="voting"
                @click="handleVote('A')"
              >
                投给 A
              </button>
              <button
                type="button"
                class="vote-btn vote-btn-b"
                :disabled="voting"
                @click="handleVote('B')"
              >
                投给 B
              </button>
            </div>
            <p v-if="detailData.isCreator" class="creator-tip">你是案件发起人，不能参与投票</p>

            <p class="note note-error" v-if="voteError">{{ voteError }}</p>
            <p class="note note-success" v-if="voteSuccess">{{ voteSuccess }}</p>
          </div>
          <div class="modal-foot">
            <button
              v-if="userStore.userInfo?.role === 'admin' || detailData.dispute.creatorId === userStore.userInfo?.id"
              type="button"
              class="btn btn-danger foot-delete"
              @click="handleDelete(detailData.dispute)"
            >
              删除案件
            </button>
            <button type="button" class="btn btn-ghost" @click="closeDetail">关闭</button>
          </div>
        </template>
      </div>
    </div>
  </section>
</template>

<style scoped>
.tab-bar {
  display: inline-flex;
  padding: 4px;
  margin-bottom: 24px;
  background: var(--well);
  border: 1px solid var(--line);
  border-radius: 12px;
}

.tab-btn {
  padding: 8px 26px;
  border: none;
  border-radius: 9px;
  background: transparent;
  color: var(--muted);
  font-size: 14px;
  transition: background-color 0.15s ease, color 0.15s ease;
}

.tab-btn:hover {
  color: var(--text);
}

.tab-btn.active {
  background: var(--surface-2);
  color: var(--orange-bright);
  font-weight: 600;
}

.dispute-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.dispute-card {
  position: relative;
  padding: 22px 24px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: border-color 0.15s ease, background-color 0.15s ease;
  overflow: hidden;
}

.dispute-card:hover,
.dispute-card:focus-visible {
  border-color: var(--line-strong);
  background: var(--surface-2);
}

/* 社区公示栏的裁决印章 */
.stamp {
  position: absolute;
  right: 26px;
  top: 50%;
  transform: translateY(-50%) rotate(-10deg);
  padding: 4px 12px;
  border: 2px solid var(--teal);
  border-radius: 6px;
  font-family: var(--font-display);
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.18em;
  color: var(--teal);
  opacity: 0.5;
  pointer-events: none;
  user-select: none;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
  padding-right: 110px;
}

.card-title {
  font-family: var(--font-display);
  font-size: 19px;
  font-weight: 700;
  color: var(--text);
}

.card-status {
  padding: 2px 11px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
  flex-shrink: 0;
}

.card-status.voting {
  background: var(--amber-soft);
  color: var(--amber);
}

.card-status.resolved {
  background: var(--teal-soft);
  color: var(--teal);
}

.card-desc {
  color: var(--muted);
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 14px;
  max-width: calc(100% - 26px);
}

.card-options {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 16px;
}

.option-tag {
  padding: 5px 12px;
  border-radius: 8px;
  font-size: 13px;
}

.option-tag b {
  font-weight: 700;
  margin-right: 4px;
}

.option-a {
  background: var(--orange-soft);
  color: var(--orange-bright);
}

.option-b {
  background: var(--teal-soft);
  color: var(--teal);
}

.vs {
  font-family: var(--font-display);
  font-size: 12px;
  color: var(--faint);
}

.card-footer {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-top: 12px;
  border-top: 1px solid var(--line);
}

.card-time {
  color: var(--faint);
  font-size: 13px;
}

.deadline {
  color: var(--amber);
  font-size: 13px;
  font-weight: 500;
  font-variant-numeric: tabular-nums;
}

.result-tag {
  padding: 2px 11px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}

.result-tag.winner-a,
.result-badge.winner-a {
  background: var(--orange-soft);
  color: var(--orange-bright);
}

.result-tag.winner-b,
.result-badge.winner-b {
  background: var(--teal-soft);
  color: var(--teal);
}

.result-tag.winner-draw,
.result-badge.winner-draw {
  background: rgba(255, 255, 255, 0.08);
  color: var(--muted);
}

.btn-delete {
  margin-left: auto;
}

.skeleton-card {
  padding: 22px 24px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
}

.skeleton-line {
  height: 14px;
  margin-bottom: 12px;
}

.skeleton-line:last-child {
  margin-bottom: 0;
}

.skeleton-title {
  width: 55%;
  height: 20px;
}

.skeleton-desc {
  width: 88%;
}

.skeleton-short {
  width: 36%;
}

.error-title {
  color: var(--red);
}

/* 弹窗内部 */
.publish-hint {
  margin-bottom: 18px;
  padding: 10px 12px;
  background: var(--teal-soft);
  border-radius: 8px;
  color: var(--teal);
  font-size: 13px;
  line-height: 1.6;
}

.detail-modal {
  width: min(580px, 100%);
}

.detail-loading {
  padding: 48px 24px;
  text-align: center;
  color: var(--muted);
}

.detail-desc {
  padding: 14px 16px;
  background: var(--well);
  border-radius: 10px;
  color: var(--text);
  font-size: 14px;
  line-height: 1.75;
  white-space: pre-wrap;
}

.detail-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px 14px;
  margin: 16px 0 20px;
  font-size: 13px;
  color: var(--muted);
}

.detail-time {
  color: var(--faint);
}

.status-badge,
.result-badge {
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}

.status-badge.voting {
  background: var(--amber-soft);
  color: var(--amber);
}

.status-badge.resolved {
  background: var(--teal-soft);
  color: var(--teal);
}

.vote-section {
  margin-bottom: 20px;
}

.vote-bar-group {
  margin-bottom: 16px;
}

.vote-label {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
  font-size: 14px;
}

.option-a-label {
  color: var(--orange-bright);
  font-weight: 500;
}

.option-b-label {
  color: var(--teal);
  font-weight: 500;
}

.vote-count {
  color: var(--muted);
  font-size: 13px;
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}

.progress-bar {
  height: 10px;
  background: var(--well);
  border-radius: 999px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 999px;
  transition: width 0.4s ease;
}

.progress-a {
  background: var(--orange);
}

.progress-b {
  background: var(--teal);
}

.vote-actions {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
}

.vote-btn {
  flex: 1;
  padding: 12px 14px;
  background: transparent;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  transition: background-color 0.15s ease, opacity 0.15s ease;
}

.vote-btn:disabled {
  opacity: 0.5;
}

.vote-btn-a {
  color: var(--orange-bright);
  border: 1px solid rgba(242, 153, 74, 0.45);
}

.vote-btn-a:hover:not(:disabled) {
  background: var(--orange-soft);
}

.vote-btn-b {
  color: var(--teal);
  border: 1px solid rgba(62, 198, 165, 0.45);
}

.vote-btn-b:hover:not(:disabled) {
  background: var(--teal-soft);
}

.creator-tip {
  text-align: center;
  color: var(--faint);
  font-size: 13px;
  margin-bottom: 8px;
}

.foot-delete {
  margin-right: auto;
}

@media (max-width: 600px) {
  .dispute-card {
    padding: 18px;
  }

  .card-header {
    padding-right: 0;
    flex-wrap: wrap;
  }

  .stamp {
    display: none;
  }

  .card-desc {
    max-width: none;
  }

  .btn-delete {
    margin-left: 0;
  }

  .card-footer {
    flex-wrap: wrap;
  }
}
</style>
