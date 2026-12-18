<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { publishProduct } from "@/untils/ProductRequest";

const router = useRouter();

const form = ref({
  title: "",
  description: "",
  price: "",
  category: "",
  contactType: "",
  contactValue: ""
});

const imageFile = ref(null);
const imagePreview = ref("");
const loading = ref(false);
const errorMsg = ref("");
const successMsg = ref("");

const categories = ["电子产品", "书籍", "生活用品", "服饰", "运动器材", "其他"];

const handleImageChange = (e) => {
  const file = e.target.files[0];
  if (file) {
    imageFile.value = file;
    const reader = new FileReader();
    reader.onload = (event) => {
      imagePreview.value = event.target.result;
    };
    reader.readAsDataURL(file);
  }
};

const removeImage = () => {
  imageFile.value = null;
  imagePreview.value = "";
};

const handleSubmit = async () => {
  errorMsg.value = "";
  successMsg.value = "";

  if (!form.value.title.trim()) {
    errorMsg.value = "请输入商品标题";
    return;
  }
  if (!form.value.price || Number(form.value.price) <= 0) {
    errorMsg.value = "请输入有效的商品价格";
    return;
  }
  if (form.value.contactType && !form.value.contactValue.trim()) {
    errorMsg.value = "请填写" + form.value.contactType + "号";
    return;
  }

  loading.value = true;
  try {
    const formData = new FormData();
    formData.append("title", form.value.title);
    formData.append("description", form.value.description);
    formData.append("price", form.value.price);
    formData.append("category", form.value.category);
    if (imageFile.value) {
      formData.append("image", imageFile.value);
    }
    if (form.value.contactType) {
      formData.append("contactType", form.value.contactType);
      formData.append("contactValue", form.value.contactValue);
    }

    const res = await publishProduct(formData);
    if (res.code === 200) {
      successMsg.value = "发布成功！";
      form.value = { title: "", description: "", price: "", category: "", contactType: "", contactValue: "" };
      imageFile.value = null;
      imagePreview.value = "";
      setTimeout(() => {
        router.push("/market");
      }, 1500);
    } else {
      errorMsg.value = res.msg || "发布失败";
    }
  } catch {
    errorMsg.value = "网络错误，请稍后重试";
  } finally {
    loading.value = false;
  }
};
</script>

<template>
  <section class="page publish-page">
    <div class="page-head">
      <div>
        <h1 class="page-title">发布好物</h1>
        <p class="page-sub">把闲置摆上摊位，留给需要它的邻居。</p>
      </div>
    </div>

    <form class="publish-form" @submit.prevent="handleSubmit">
      <div class="form-field">
        <label for="product-title">商品标题 <span class="req">*</span></label>
        <input
          id="product-title"
          v-model="form.title"
          type="text"
          class="control"
          placeholder="例如：九成新机械键盘"
          maxlength="100"
        />
      </div>

      <div class="form-field">
        <label for="product-desc">商品描述</label>
        <textarea
          id="product-desc"
          v-model="form.description"
          class="control"
          placeholder="描述商品状况、使用时长、交易方式等"
          rows="5"
        ></textarea>
      </div>

      <div class="form-row">
        <div class="form-field">
          <label for="product-price">价格 <span class="req">*</span></label>
          <div class="price-input">
            <span class="price-symbol" aria-hidden="true">￥</span>
            <input
              id="product-price"
              v-model="form.price"
              type="number"
              class="control"
              step="0.01"
              min="0"
              placeholder="0.00"
            />
          </div>
        </div>

        <div class="form-field">
          <label for="product-category">商品分类</label>
          <select id="product-category" v-model="form.category" class="control">
            <option value="">请选择分类</option>
            <option v-for="cat in categories" :key="cat" :value="cat">
              {{ cat }}
            </option>
          </select>
        </div>
      </div>

      <div class="form-field">
        <label for="image-upload">商品图片</label>
        <div class="image-upload">
          <input
            type="file"
            accept=".jpg,.jpeg,.png"
            @change="handleImageChange"
            class="file-input"
            id="image-upload"
          />
          <label for="image-upload" class="upload-area" v-if="!imagePreview">
            <span class="upload-icon" aria-hidden="true">+</span>
            <span>点击上传图片（支持 jpg / png）</span>
          </label>
          <div class="image-preview" v-else>
            <img :src="imagePreview" alt="商品图片预览" />
            <button type="button" class="remove-btn" aria-label="移除图片" @click="removeImage">
              ×
            </button>
          </div>
        </div>
      </div>

      <div class="form-field">
        <label>联系方式（选填，只能选一种）</label>
        <div class="contact-radios" role="radiogroup" aria-label="联系方式类型">
          <label class="radio-item" :class="{ active: form.contactType === '微信' }">
            <input type="radio" v-model="form.contactType" value="微信" />
            <span>微信</span>
          </label>
          <label class="radio-item" :class="{ active: form.contactType === 'QQ' }">
            <input type="radio" v-model="form.contactType" value="QQ" />
            <span>QQ</span>
          </label>
          <label class="radio-item" :class="{ active: form.contactType === '电话' }">
            <input type="radio" v-model="form.contactType" value="电话" />
            <span>电话</span>
          </label>
        </div>
        <input
          v-if="form.contactType"
          v-model="form.contactValue"
          type="text"
          class="control contact-input"
          :placeholder="'请输入' + form.contactType + '号'"
        />
      </div>

      <p class="note note-error form-note" v-if="errorMsg" role="alert">{{ errorMsg }}</p>
      <p class="note note-success form-note" v-if="successMsg">{{ successMsg }}</p>

      <button type="submit" class="btn btn-primary submit-btn" :disabled="loading">
        {{ loading ? "发布中..." : "发布好物" }}
      </button>
    </form>
  </section>
</template>

<style scoped>
.publish-page {
  max-width: 760px;
}

.publish-form {
  padding: 30px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-top: 2px solid var(--orange);
  border-radius: var(--radius-md);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}

.price-input {
  position: relative;
}

.price-symbol {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--orange-bright);
  font-size: 15px;
  font-weight: 600;
  pointer-events: none;
}

.price-input input {
  padding-left: 32px;
  font-variant-numeric: tabular-nums;
}

.image-upload {
  position: relative;
}

.file-input {
  position: absolute;
  width: 1px;
  height: 1px;
  opacity: 0;
  pointer-events: none;
}

.upload-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  height: 170px;
  background: var(--well);
  border: 1px dashed var(--line-strong);
  border-radius: 10px;
  color: var(--muted);
  font-size: 14px;
  cursor: pointer;
  transition: border-color 0.15s ease, color 0.15s ease;
}

.upload-area:hover {
  border-color: var(--orange);
  color: var(--orange-bright);
}

.file-input:focus-visible + .upload-area {
  border-color: var(--orange);
  box-shadow: 0 0 0 3px var(--orange-soft);
}

.upload-icon {
  font-size: 38px;
  line-height: 1;
  font-weight: 300;
}

.image-preview {
  position: relative;
  width: 200px;
}

.image-preview img {
  width: 100%;
  border-radius: 10px;
  border: 1px solid var(--line);
}

.remove-btn {
  position: absolute;
  top: -8px;
  right: -8px;
  width: 26px;
  height: 26px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: var(--red);
  color: #1a0b0a;
  border: none;
  font-size: 16px;
  font-weight: 700;
  line-height: 1;
}

.contact-radios {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 12px;
}

.radio-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border: 1px solid var(--line-strong);
  border-radius: 999px;
  color: var(--muted);
  font-size: 14px;
  cursor: pointer;
  transition: border-color 0.15s ease, color 0.15s ease, background-color 0.15s ease;
}

.radio-item:hover {
  color: var(--text);
}

.radio-item.active {
  border-color: var(--orange);
  background: var(--orange-soft);
  color: var(--orange-bright);
  font-weight: 600;
}

.radio-item input[type="radio"] {
  accent-color: var(--orange);
  margin: 0;
}

.form-note {
  margin-bottom: 14px;
}

.submit-btn {
  width: 100%;
  padding: 12px 20px;
  font-size: 15px;
}

@media (max-width: 600px) {
  .publish-form {
    padding: 20px 16px;
  }

  .form-row {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
