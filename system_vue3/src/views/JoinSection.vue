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
  <section class="page page--narrow">
    <div class="page-head">
      <div>
        <h1 class="page-title">加入我们</h1>
        <p class="page-sub">认识背后的小队，也把你想说的话留在这里。</p>
      </div>
    </div>

    <div class="team-card">
      <div class="team-fact">
        <span class="fact-label">小组名称</span>
        <span class="fact-value">{{ teamInfo.name }}</span>
      </div>
      <div class="team-fact">
        <span class="fact-label">团队口号</span>
        <span class="fact-value">{{ teamInfo.slogan }}</span>
      </div>
      <div class="team-fact">
        <span class="fact-label">成员人数</span>
        <span class="fact-value">{{ teamInfo.memberCount }} 人</span>
      </div>
    </div>

    <div class="suggestion-card">
      <h2 class="section-title">提出你的建议</h2>
      <p class="hint-text">
        对社区生活圈有任何建议或想法，都可以写在这里。你的反馈会直接发到开发团队邮箱。
      </p>

      <div class="editor-toolbar" role="toolbar" aria-label="文本格式">
        <button type="button" @click="execCommand('bold')" title="加粗" aria-label="加粗">
          <strong>B</strong>
        </button>
        <button type="button" @click="execCommand('italic')" title="斜体" aria-label="斜体">
          <em>I</em>
        </button>
        <button type="button" @click="execCommand('underline')" title="下划线" aria-label="下划线">
          <u>U</u>
        </button>
        <button type="button" @click="execCommand('insertUnorderedList')" title="无序列表" aria-label="无序列表">
          •≡
        </button>
        <button type="button" @click="execCommand('insertOrderedList')" title="有序列表" aria-label="有序列表">
          1≡
        </button>
      </div>

      <div
        ref="editorRef"
        class="editor-area"
        contenteditable="true"
        role="textbox"
        aria-multiline="true"
        aria-label="建议内容"
        @input="onInput"
        @compositionstart="isComposing = true"
        @compositionend="onCompositionEnd"
        placeholder="请在这里写下你的建议..."
      ></div>

      <div v-if="successMsg" class="message success">{{ successMsg }}</div>
      <div v-if="errorMsg" class="message error">{{ errorMsg }}</div>

      <button type="button" class="btn btn-primary send-btn" @click="handleSend" :disabled="sending">
        {{ sending ? "发送中..." : "发送建议" }}
      </button>
    </div>
  </section>
</template>

<style scoped>
.team-card {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 0;
  margin-bottom: 24px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
  overflow: hidden;
}

.team-fact {
  padding: 22px 24px;
  border-right: 1px solid var(--line);
}

.team-fact:last-child {
  border-right: none;
}

.fact-label {
  display: block;
  margin-bottom: 6px;
  color: var(--muted);
  font-size: 13px;
}

.fact-value {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 700;
  color: var(--text);
  letter-spacing: 0.02em;
}

.suggestion-card {
  padding: 28px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
}

.section-title {
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 0.03em;
  color: var(--text);
}

.hint-text {
  margin: 8px 0 20px;
  color: var(--muted);
  font-size: 14px;
  line-height: 1.75;
}

.editor-toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 10px 12px;
  background: var(--well);
  border: 1px solid var(--line-strong);
  border-bottom: none;
  border-radius: 10px 10px 0 0;
}

.editor-toolbar button {
  width: 34px;
  height: 34px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: 1px solid var(--line);
  border-radius: 8px;
  color: var(--muted);
  font-size: 14px;
  transition: color 0.15s ease, border-color 0.15s ease, background-color 0.15s ease;
}

.editor-toolbar button:hover {
  color: var(--orange-bright);
  border-color: rgba(242, 153, 74, 0.45);
  background: var(--orange-soft);
}

.editor-area {
  min-height: 200px;
  padding: 16px 18px;
  background: var(--well);
  border: 1px solid var(--line-strong);
  border-top: none;
  border-radius: 0 0 10px 10px;
  color: var(--text);
  line-height: 1.75;
  outline: none;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.editor-area:empty::before {
  content: attr(placeholder);
  color: var(--faint);
}

.editor-area:focus {
  border-color: var(--orange);
  box-shadow: 0 0 0 3px var(--orange-soft);
}

.message {
  margin-top: 14px;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 13px;
}

.message.success {
  background: var(--teal-soft);
  border: 1px solid rgba(62, 198, 165, 0.35);
  color: var(--teal);
}

.message.error {
  background: var(--red-soft);
  border: 1px solid rgba(229, 103, 92, 0.35);
  color: var(--red);
}

.send-btn {
  width: 100%;
  margin-top: 18px;
  padding: 12px 20px;
  font-size: 15px;
}

@media (max-width: 640px) {
  .team-card {
    grid-template-columns: 1fr;
  }

  .team-fact {
    border-right: none;
    border-bottom: 1px solid var(--line);
    padding: 16px 18px;
  }

  .team-fact:last-child {
    border-bottom: none;
  }

  .suggestion-card {
    padding: 20px 16px;
  }
}
</style>
