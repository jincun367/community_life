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
  <section class="page-container">
    <div class="page-header">
      <h1>正义法庭</h1>
      <button class="publish-btn" @click="openPublishModal">+ 发起纠纷</button>
    </div>

    <div class="tab-bar">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-btn"
        :class="{ active: activeTab === tab.key }"
        @click="activeTab = tab.key"
      >
        {{ tab.label }}
      </button>
    </div>

    <div class="dispute-list" v-if="!loading && !errorMsg && filteredDisputes.length > 0">
      <div
        class="dispute-card"
        v-for="dispute in filteredDisputes"
        :key="dispute.id"
        @click="openDetail(dispute)"
      >
        <div class="card-header">
          <h3 class="card-title">{{ dispute.title }}</h3>
          <span class="card-status" :class="dispute.status === '已裁决' ? 'resolved' : 'voting'">
            {{ dispute.status }}
          </span>
        </div>
        <p class="card-desc">{{ dispute.description || "暂无描述" }}</p>
        <div class="card-options">
          <span class="option-tag option-a">A: {{ dispute.optionA }}</span>
          <span class="vs">VS</span>
          <span class="option-tag option-b">B: {{ dispute.optionB }}</span>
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
            class="btn-delete"
            @click.stop="handleDelete(dispute)"
          >
            删除
          </button>
        </div>
      </div>
    </div>

    <div class="skeleton-list" v-if="loading">
      <div class="skeleton-card" v-for="n in 3" :key="n">
        <div class="skeleton-line skeleton-title"></div>
        <div class="skeleton-line skeleton-desc"></div>
        <div class="skeleton-line skeleton-short"></div>
      </div>
    </div>

    <div class="empty-state" v-if="!loading && !errorMsg && filteredDisputes.length === 0">
      <div class="empty-icon">⚖️</div>
      <p v-if="activeTab === 'voting'">暂无进行中的案件，去发起一个吧！</p>
      <p v-else>暂无已裁决的案件</p>
    </div>

    <div class="error-state" v-if="!loading && errorMsg">
      <p>{{ errorMsg }}</p>
      <button class="retry-btn" @click="loadDisputes">重新加载</button>
    </div>

    <div class="modal-overlay" v-if="showPublishModal" @click.self="closePublishModal">
      <div class="modal-box">
        <h2>发起纠纷</h2>
        <div class="form-group">
          <label>案件标题 <span class="required">*</span></label>
          <input
            v-model="publishForm.title"
            type="text"
            placeholder="请输入案件标题"
            maxlength="200"
          />
        </div>
        <div class="form-group">
          <label>案件描述</label>
          <textarea
            v-model="publishForm.description"
            placeholder="请详细描述纠纷情况"
            rows="4"
          ></textarea>
        </div>
        <div class="form-group">
          <label>选项A <span class="required">*</span></label>
          <input
            v-model="publishForm.optionA"
            type="text"
            placeholder="例如：支持买家，退货退款"
            maxlength="200"
          />
        </div>
        <div class="form-group">
          <label>选项B <span class="required">*</span></label>
          <input
            v-model="publishForm.optionB"
            type="text"
            placeholder="例如：支持卖家，驳回退款"
            maxlength="200"
          />
        </div>
        <p class="error-msg" v-if="publishError">{{ publishError }}</p>
        <p class="success-msg" v-if="publishSuccess">{{ publishSuccess }}</p>
        <div class="modal-actions">
          <button class="cancel-btn" @click="closePublishModal">取消</button>
          <button class="submit-btn" :disabled="publishing" @click="handlePublish">
            {{ publishing ? "发布中..." : "确认发布" }}
          </button>
        </div>
      </div>
    </div>

    <div class="modal-overlay" v-if="showDetailModal" @click.self="closeDetail">
      <div class="modal-box detail-modal">
        <div v-if="detailLoading" class="detail-loading">加载中...</div>
        <template v-else-if="detailData">
          <h2>{{ detailData.dispute.title }}</h2>
          <p class="detail-desc">{{ detailData.dispute.description || "暂无描述" }}</p>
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
            <span v-if="detailData.dispute.status === '投票中'">
              {{ getTimeRemaining(detailData.dispute.voteDeadline) }}
            </span>
            <span v-else class="result-badge" :class="getResultClass(detailData.dispute.result)">
              {{ getResultText(detailData.dispute.result) }}
            </span>
            <span>创建时间：{{ formatDate(detailData.dispute.createdAt) }}</span>
          </div>

          <div class="vote-section">
            <div class="vote-bar-group">
              <div class="vote-label">
                <span class="option-a-label">A: {{ detailData.dispute.optionA }}</span>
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
                <span class="option-b-label">B: {{ detailData.dispute.optionB }}</span>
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
              class="vote-btn vote-btn-a"
              :disabled="voting"
              @click="handleVote('A')"
            >
              投给 A
            </button>
            <button
              class="vote-btn vote-btn-b"
              :disabled="voting"
              @click="handleVote('B')"
            >
              投给 B
            </button>
          </div>
          <p v-if="detailData.isCreator" class="creator-tip">你是案件发起人，不能投票</p>

          <p class="error-msg" v-if="voteError">{{ voteError }}</p>
          <p class="success-msg" v-if="voteSuccess">{{ voteSuccess }}</p>

          <div class="modal-actions">
            <button
              v-if="userStore.userInfo?.role === 'admin' || detailData.dispute.creatorId === userStore.userInfo?.id"
              class="btn-delete"
              @click="handleDelete(detailData.dispute)"
            >
              删除案件
            </button>
            <button class="cancel-btn" @click="closeDetail">关闭</button>
          </div>
        </template>
      </div>
    </div>
  </section>
</template>

<style scoped>
.page-container {
  padding: 60px;
  max-width: 900px;
  margin: 0 auto;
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

.publish-btn {
  padding: 10px 24px;
  background: #3FB950;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 500;
  transition: background 0.2s;
}

.publish-btn:hover {
  background: #2ea043;
}

.tab-bar {
  display: flex;
  gap: 0;
  margin-bottom: 30px;
  background: #161B22;
  border: 1px solid #30363D;
  border-radius: 10px;
  padding: 4px;
}

.tab-btn {
  flex: 1;
  padding: 10px 20px;
  border: none;
  background: transparent;
  border-radius: 8px;
  cursor: pointer;
  font-size: 15px;
  color: #8B949E;
  transition: all 0.2s;
}

.tab-btn.active {
  background: #1C2333;
  color: #E6EDF3;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.dispute-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dispute-card {
  padding: 24px;
  background: #161B22;
  border: 1px solid #30363D;
  border-radius: 12px;
  cursor: pointer;
  transition: transform 0.15s, box-shadow 0.15s, background 0.15s;
}

.dispute-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.4);
  background: #1C2333;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.card-title {
  margin: 0;
  font-size: 17px;
  color: #E6EDF3;
}

.card-status {
  padding: 3px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.card-status.voting {
  background: rgba(210, 153, 34, 0.15);
  color: #D29922;
}

.card-status.resolved {
  background: rgba(63, 185, 80, 0.15);
  color: #3FB950;
}

.card-desc {
  color: #8B949E;
  font-size: 14px;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-options {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.option-tag {
  padding: 4px 12px;
  border-radius: 6px;
  font-size: 13px;
}

.option-a {
  background: rgba(77, 107, 254, 0.15);
  color: #4D6BFE;
}

.option-b {
  background: rgba(248, 81, 73, 0.15);
  color: #F85149;
}

.vs {
  color: #6E7681;
  font-weight: bold;
  font-size: 13px;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-time {
  color: #6E7681;
  font-size: 13px;
}

.deadline {
  color: #D29922;
  font-size: 13px;
  font-weight: 500;
}

.result-tag {
  padding: 3px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.result-tag.winner-a {
  background: rgba(77, 107, 254, 0.15);
  color: #4D6BFE;
}

.result-tag.winner-b {
  background: rgba(248, 81, 73, 0.15);
  color: #F85149;
}

.result-tag.winner-draw {
  background: rgba(139, 148, 158, 0.15);
  color: #8B949E;
}

.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-card {
  padding: 24px;
  background: #161B22;
  border-radius: 12px;
  border: 1px solid #30363D;
}

.skeleton-line {
  background: #1C2333;
  border-radius: 4px;
  margin-bottom: 10px;
}

.skeleton-title {
  width: 60%;
  height: 20px;
}

.skeleton-desc {
  width: 90%;
  height: 14px;
}

.skeleton-short {
  width: 40%;
  height: 14px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #8B949E;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.error-state {
  text-align: center;
  padding: 40px 20px;
  color: #F85149;
}

.retry-btn {
  margin-top: 12px;
  padding: 8px 20px;
  background: #4D6BFE;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.retry-btn:hover {
  background: #3D5BEE;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-box {
  background: #161B22;
  border: 1px solid #30363D;
  border-radius: 16px;
  padding: 32px;
  width: 520px;
  max-height: 80vh;
  overflow-y: auto;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.5);
}

.modal-box h2 {
  margin: 0 0 20px 0;
  color: #E6EDF3;
}

.form-group {
  margin-bottom: 18px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  color: #E6EDF3;
  font-size: 14px;
  font-weight: 500;
}

.required {
  color: #F85149;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #30363D;
  border-radius: 8px;
  font-size: 14px;
  box-sizing: border-box;
  outline: none;
  transition: border-color 0.2s;
  font-family: inherit;
  background: #0D1117;
  color: #E6EDF3;
}

.form-group input:focus,
.form-group textarea:focus {
  border-color: #4D6BFE;
}

.form-group input::placeholder,
.form-group textarea::placeholder {
  color: #6E7681;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 20px;
}

.cancel-btn {
  padding: 10px 24px;
  background: #1C2333;
  color: #8B949E;
  border: 1px solid #30363D;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
}

.cancel-btn:hover {
  background: #30363D;
}

.submit-btn {
  padding: 10px 24px;
  background: #3FB950;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
}

.submit-btn:hover {
  background: #2ea043;
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.detail-modal {
  width: 560px;
}

.detail-loading {
  text-align: center;
  padding: 40px;
  color: #8B949E;
}

.detail-desc {
  color: #8B949E;
  font-size: 15px;
  line-height: 1.6;
  margin: 0 0 16px 0;
  padding: 16px;
  background: #0D1117;
  border-radius: 8px;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 13px;
  color: #8B949E;
  margin-bottom: 20px;
}

.status-badge {
  padding: 2px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.voting {
  background: rgba(210, 153, 34, 0.15);
  color: #D29922;
}

.status-badge.resolved {
  background: rgba(63, 185, 80, 0.15);
  color: #3FB950;
}

.result-badge {
  padding: 2px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.result-badge.winner-a {
  background: rgba(77, 107, 254, 0.15);
  color: #4D6BFE;
}

.result-badge.winner-b {
  background: rgba(248, 81, 73, 0.15);
  color: #F85149;
}

.result-badge.winner-draw {
  background: rgba(139, 148, 158, 0.15);
  color: #8B949E;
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
  margin-bottom: 6px;
  font-size: 14px;
}

.option-a-label {
  color: #4D6BFE;
  font-weight: 500;
}

.option-b-label {
  color: #F85149;
  font-weight: 500;
}

.vote-count {
  color: #8B949E;
  font-size: 13px;
}

.progress-bar {
  height: 24px;
  background: #0D1117;
  border-radius: 12px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 12px;
  transition: width 0.5s ease;
}

.progress-a {
  background: linear-gradient(90deg, #4D6BFE, #3D5BEE);
}

.progress-b {
  background: linear-gradient(90deg, #F85149, #da3633);
}

.vote-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.vote-btn {
  flex: 1;
  padding: 14px;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s, transform 0.1s;
}

.vote-btn:active {
  transform: scale(0.97);
}

.vote-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.vote-btn-a {
  background: rgba(77, 107, 254, 0.15);
  color: #4D6BFE;
  border: 1px solid rgba(77, 107, 254, 0.3);
}

.vote-btn-a:hover:not(:disabled) {
  background: rgba(77, 107, 254, 0.25);
}

.vote-btn-b {
  background: rgba(248, 81, 73, 0.15);
  color: #F85149;
  border: 1px solid rgba(248, 81, 73, 0.3);
}

.vote-btn-b:hover:not(:disabled) {
  background: rgba(248, 81, 73, 0.25);
}

.creator-tip {
  text-align: center;
  color: #6E7681;
  font-size: 13px;
  margin: 0 0 16px 0;
}

.error-msg {
  color: #F85149;
  font-size: 14px;
  margin: 8px 0 0 0;
}

.success-msg {
  color: #3FB950;
  font-size: 14px;
  margin: 8px 0 0 0;
}

.btn-delete {
  padding: 8px 20px;
  background: #F85149;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.2s;
}

.btn-delete:hover {
  background: #da3633;
}
</style>
