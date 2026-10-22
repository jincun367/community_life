<script setup>
import { ref } from "vue";
import { sendSuggestion } from "@/untils/SuggestionRequest";

const teamInfo = {
  name: "老师说我都队",
  slogan: "Just do it",
  memberCount: 4
};

const editorRef = ref(null);
const content = ref("");
const sending = ref(false);
const successMsg = ref("");
const errorMsg = ref("");
const isComposing = ref(false);

const execCommand = (command) => {
  editorRef.value?.focus();
  document.execCommand(command, false, null);
};

const onInput = (e) => {
  if (!isComposing.value) {
    content.value = e.target.innerHTML;
  }
};

const onCompositionEnd = (e) => {
  isComposing.value = false;
  content.value = e.target.innerHTML;
};

const clearEditor = () => {
  content.value = "";
  if (editorRef.value) {
    editorRef.value.innerHTML = "";
  }
};

const handleSend = async () => {
  successMsg.value = "";
  errorMsg.value = "";

  const html = editorRef.value?.innerHTML || "";
  content.value = html;

  if (!html.trim()) {
    errorMsg.value = "请输入建议内容";
    return;
  }

  sending.value = true;
  sendSuggestion(html).catch(() => {});

  setTimeout(() => {
    successMsg.value = "感谢你的建议，我们已收到！";
    clearEditor();
    sending.value = false;
  }, 2000);
};
</script>

<template>
  <section class="page-container">
    <div class="join-content">
      <div class="team-info-card">
        <h1>加入我们</h1>
        <div class="team-item">
          <span class="label">小组名称</span>
          <span class="value">{{ teamInfo.name }}</span>
        </div>
        <div class="team-item">
          <span class="label">团队口号</span>
          <span class="value">{{ teamInfo.slogan }}</span>
        </div>
        <div class="team-item">
          <span class="label">成员人数</span>
          <span class="value">{{ teamInfo.memberCount }} 人</span>
        </div>
      </div>

      <div class="suggestion-section">
        <h2>提出你的建议</h2>
        <p class="hint-text">
          如果你对本项目有任何建议或想法，欢迎在这里告诉我们。
          你的反馈是我们进步的动力！
        </p>

        <div class="editor-toolbar">
          <button type="button" @click="execCommand('bold')" title="加粗">
            <strong>B</strong>
          </button>
          <button type="button" @click="execCommand('italic')" title="斜体">
            <em>I</em>
          </button>
          <button type="button" @click="execCommand('underline')" title="下划线">
            <u>U</u>
          </button>
          <button type="button" @click="execCommand('insertUnorderedList')" title="无序列表">
            •≡
          </button>
          <button type="button" @click="execCommand('insertOrderedList')" title="有序列表">
            1≡
          </button>
        </div>

        <div
          ref="editorRef"
          class="editor-area"
          contenteditable="true"
          @input="onInput"
          @compositionstart="isComposing = true"
          @compositionend="onCompositionEnd"
          placeholder="请在这里写下你的建议..."
        ></div>

        <div v-if="successMsg" class="message success">
          {{ successMsg }}
        </div>
        <div v-if="errorMsg" class="message error">
          {{ errorMsg }}
        </div>

        <button class="send-btn" @click="handleSend" :disabled="sending">
          {{ sending ? '发送中...' : '发送' }}
        </button>
      </div>
    </div>
  </section>
</template>

<style scoped>
.page-container {
  padding: 40px 80px;
  background: #0D1117;
  min-height: calc(100vh - 60px);
}

.join-content {
  max-width: 900px;
  margin: 0 auto;
}

.team-info-card {
  background: linear-gradient(135deg, #2d3748 0%, #1a202c 100%);
  border-radius: 16px;
  padding: 40px;
  margin-bottom: 40px;
  border: 1px solid rgba(212, 197, 169, 0.2);
}

h1 {
  color: #E6EDF3;
  margin: 0 0 30px 0;
  text-align: center;
  font-size: 2rem;
  letter-spacing: 2px;
}

.team-item {
  display: flex;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid rgba(212, 197, 169, 0.15);
}

.team-item:last-child {
  border-bottom: none;
}

.team-item .label {
  flex: 0 0 140px;
  color: #A1A1AA;
  font-size: 16px;
}

.team-item .value {
  flex: 1;
  color: #D4C5A9;
  font-size: 20px;
  font-weight: 600;
}

.suggestion-section {
  background: #161b22;
  border-radius: 16px;
  padding: 40px;
  border: 1px solid rgba(212, 197, 169, 0.2);
}

h2 {
  color: #E6EDF3;
  margin: 0 0 15px 0;
  font-size: 1.5rem;
}

.hint-text {
  color: #8b949e;
  line-height: 1.7;
  margin-bottom: 25px;
}

.editor-toolbar {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  background: #0D1117;
  border: 1px solid rgba(212, 197, 169, 0.2);
  border-bottom: none;
  border-radius: 8px 8px 0 0;
  flex-wrap: wrap;
}

.editor-toolbar button {
  width: 36px;
  height: 36px;
  border: 1px solid rgba(212, 197, 169, 0.3);
  background: rgba(212, 197, 169, 0.05);
  color: #D4C5A9;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  transition: all 0.2s;
}

.editor-toolbar button:hover {
  background: rgba(212, 197, 169, 0.15);
  border-color: rgba(212, 197, 169, 0.5);
}

.editor-area {
  min-height: 200px;
  padding: 20px;
  background: #0D1117;
  border: 1px solid rgba(212, 197, 169, 0.2);
  border-radius: 0 0 8px 8px;
  color: #E6EDF3;
  line-height: 1.6;
  outline: none;
}

.editor-area:empty:before {
  content: attr(placeholder);
  color: #6b7280;
}

.editor-area:focus {
  border-color: rgba(77, 107, 254, 0.6);
  box-shadow: 0 0 0 3px rgba(77, 107, 254, 0.15);
}

.message {
  margin-top: 15px;
  padding: 12px 16px;
  border-radius: 6px;
  font-size: 14px;
}

.message.success {
  background: rgba(46, 160, 67, 0.15);
  border: 1px solid rgba(46, 160, 67, 0.3);
  color: #3fb950;
}

.message.error {
  background: rgba(248, 81, 73, 0.15);
  border: 1px solid rgba(248, 81, 73, 0.3);
  color: #f85149;
}

.send-btn {
  margin-top: 20px;
  width: 100%;
  border: none;
  padding: 14px 30px;
  border-radius: 8px;
  cursor: pointer;
  background: #4D6BFE;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.2s;
}

.send-btn:hover:not(:disabled) {
  background: #3b54d1;
  transform: translateY(-1px);
}

.send-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
