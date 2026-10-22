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
  } catch (err) {
    errorMsg.value = "网络错误，请稍后重试";
  } finally {
    loading.value = false;
  }
};
</script>

<template>
  <section class="page-container">
    <h1>发布好物</h1>

    <form class="publish-form" @submit.prevent="handleSubmit">
      <div class="form-group">
        <label>商品标题 <span class="required">*</span></label>
        <input
          v-model="form.title"
          type="text"
          placeholder="请输入商品标题"
          maxlength="100"
        />
      </div>

      <div class="form-group">
        <label>商品描述</label>
        <textarea
          v-model="form.description"
          placeholder="请描述商品状况、使用时长等信息"
          rows="5"
        ></textarea>
      </div>

      <div class="form-row">
        <div class="form-group">
          <label>价格 <span class="required">*</span></label>
          <div class="price-input">
            <span class="price-symbol">￥</span>
            <input
              v-model="form.price"
              type="number"
              step="0.01"
              min="0"
              placeholder="0.00"
            />
          </div>
        </div>

        <div class="form-group">
          <label>商品分类</label>
          <select v-model="form.category">
            <option value="">请选择分类</option>
            <option v-for="cat in categories" :key="cat" :value="cat">
              {{ cat }}
            </option>
          </select>
        </div>
      </div>

      <div class="form-group">
        <label>商品图片</label>
        <div class="image-upload">
          <input
            type="file"
            accept=".jpg,.jpeg,.png"
            @change="handleImageChange"
            class="file-input"
            id="image-upload"
          />
          <label for="image-upload" class="upload-area" v-if="!imagePreview">
            <span class="upload-icon">+</span>
            <span>点击上传图片</span>
          </label>
          <div class="image-preview" v-else>
            <img :src="imagePreview" alt="预览" />
            <button type="button" class="remove-btn" @click="removeImage">
              ×
            </button>
          </div>
        </div>
      </div>

      <div class="form-group">
        <label>联系方式（选填，只能选一种）</label>
        <div class="contact-radios">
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
          :placeholder="'请输入' + form.contactType + '号'"
          class="contact-input"
        />
      </div>

      <p class="error-msg" v-if="errorMsg">{{ errorMsg }}</p>
      <p class="success-msg" v-if="successMsg">{{ successMsg }}</p>

      <button type="submit" class="submit-btn" :disabled="loading">
        {{ loading ? "发布中..." : "发布好物" }}
      </button>
    </form>
  </section>
</template>

<style scoped>
.page-container {
  max-width: 700px;
  margin: 0 auto;
  padding: 40px 20px;
}

h1 {
  margin-bottom: 30px;
  color: #E6EDF3;
  font-size: 24px;
}

.publish-form {
  background: #161B22;
  border: 1px solid #30363D;
  padding: 40px;
  border-radius: 12px;
}

.form-group {
  margin-bottom: 24px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #E6EDF3;
}

.required {
  color: #F85149;
}

.form-group input[type="text"],
.form-group input[type="number"],
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #30363D;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.2s;
  box-sizing: border-box;
  background: #0D1117;
  color: #E6EDF3;
}

.form-group input:focus,
.form-group textarea:focus,
.form-group select:focus {
  outline: none;
  border-color: #4D6BFE;
}

.form-group input::placeholder,
.form-group textarea::placeholder {
  color: #6E7681;
}

.form-group textarea {
  resize: vertical;
}

.form-row {
  display: flex;
  gap: 20px;
}

.form-row .form-group {
  flex: 1;
}

.price-input {
  position: relative;
}

.price-symbol {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: #8B949E;
  font-size: 16px;
}

.price-input input {
  padding-left: 30px !important;
}

.image-upload {
  position: relative;
}

.file-input {
  display: none;
}

.upload-area {
  display: flex !important;
  flex-direction: column !important;
  align-items: center !important;
  justify-content: center !important;
  gap: 12px;
  height: 180px;
  border: 2px dashed #30363D;
  border-radius: 8px;
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s;
  color: #8B949E;
  font-size: 15px;
  width: 100%;
}

.upload-area:hover {
  border-color: #4D6BFE;
  color: #4D6BFE;
}

.upload-icon {
  font-size: 44px;
  line-height: 1;
  font-weight: 300;
}

.image-preview {
  position: relative;
  width: 200px;
}

.image-preview img {
  width: 100%;
  border-radius: 8px;
  display: block;
}

.remove-btn {
  position: absolute;
  top: -8px;
  right: -8px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #F85149;
  color: white;
  border: none;
  font-size: 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.contact-radios {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border: 1px solid #30363D;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  color: #8B949E;
}

.radio-item:hover {
  border-color: #4D6BFE;
}

.radio-item.active {
  border-color: #4D6BFE;
  background: rgba(77, 107, 254, 0.1);
  color: #4D6BFE;
}

.radio-item input[type="radio"] {
  accent-color: #4D6BFE;
}

.contact-input {
  width: 100% !important;
}

.error-msg {
  color: #F85149;
  font-size: 14px;
  margin-bottom: 16px;
}

.success-msg {
  color: #3FB950;
  font-size: 14px;
  margin-bottom: 16px;
}

.submit-btn {
  width: 100%;
  padding: 12px;
  background: #4D6BFE;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.2s;
}

.submit-btn:hover {
  background: #3D5BEE;
}

.submit-btn:disabled {
  background: #30363D;
  cursor: not-allowed;
}
</style>
