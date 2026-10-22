<script setup>
import { ref, reactive, computed, onMounted } from "vue";
import { getProductList, deleteProduct } from "@/untils/ProductRequest";
import { useUserStore } from "@/stores/user";

const userStore = useUserStore();
const BASE_URL = "http://localhost:8080";

const categories = ["全部", "电子产品", "书籍", "生活用品", "服饰", "运动器材", "其他"];

const products = ref([]);
const loading = ref(true);
const error = ref("");
const expandedContacts = reactive({});

const searchKeyword = ref("");
const activeCategory = ref("全部");

const filteredProducts = computed(() => {
  let result = products.value;
  if (activeCategory.value !== "全部") {
    result = result.filter((p) => p.category === activeCategory.value);
  }
  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.trim().toLowerCase();
    result = result.filter((p) => p.title && p.title.toLowerCase().includes(keyword));
  }
  return result;
});

const selectCategory = (cat) => {
  activeCategory.value = cat;
};

const clearSearch = () => {
  searchKeyword.value = "";
};

const loadProducts = async () => {
  loading.value = true;
  error.value = "";
  try {
    const res = await getProductList();
    products.value = res.code === 200 ? res.data || [] : [];
    if (res.code !== 200) {
      error.value = res.msg || "加载失败";
    }
  } catch (err) {
    error.value = "加载失败，请稍后重试";
  } finally {
    loading.value = false;
  }
};

const getImageUrl = (imageUrl) => {
  if (!imageUrl) return "";
  if (imageUrl.startsWith("http")) return imageUrl;
  return BASE_URL + imageUrl;
};

const formatPrice = (price) => {
  return Number(price).toFixed(2);
};

const toggleContact = (id) => {
  expandedContacts[id] = !expandedContacts[id];
};

const contactIcon = (type) => {
  const map = { "微信": "💬", "QQ": "🐧", "电话": "📞" };
  return map[type] || "📞";
};

const handleDelete = async (product) => {
  if (!confirm("确定要删除这个商品吗？")) return;
  try {
    const res = await deleteProduct(product.id);
    if (res.code === 200) {
      products.value = products.value.filter((p) => p.id !== product.id);
    } else {
      alert(res.msg || "删除失败");
    }
  } catch {
    alert("网络错误，请稍后重试");
  }
};

onMounted(() => {
  loadProducts();
});
</script>

<template>
  <section class="page-container">
    <div class="page-header">
      <h1>生活集市</h1>
      <button class="retry-btn" v-if="error" @click="loadProducts">重新加载</button>
    </div>

    <div class="filter-bar" v-if="!loading && !error && products.length > 0">
      <div class="search-box">
        <span class="search-icon">🔍</span>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索商品名称..."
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

    <div class="result-info" v-if="!loading && !error && products.length > 0">
      共 <span class="count">{{ filteredProducts.length }}</span> 件商品
      <span v-if="activeCategory !== '全部' || searchKeyword">（已筛选）</span>
    </div>

    <div class="goods-list" v-if="!loading && !error && filteredProducts.length > 0">
      <div class="goods-card" v-for="product in filteredProducts" :key="product.id">
        <div class="card-image">
          <img
            v-lazy="getImageUrl(product.imageUrl)"
            :alt="product.title"
          />
          <span class="category-tag" v-if="product.category">{{ product.category }}</span>
        </div>
        <div class="card-body">
          <h3 class="card-title">{{ product.title }}</h3>
          <p class="card-price">￥{{ formatPrice(product.price) }}</p>
          <div class="card-contact">
            <button
              v-if="product.contactType"
              class="contact-toggle"
              @click.stop="toggleContact(product.id)"
            >
              <span>{{ contactIcon(product.contactType) }}</span>
              <span>查看联系方式</span>
              <span class="arrow" :class="{ open: expandedContacts[product.id] }">▾</span>
            </button>
            <div
              v-if="product.contactType && expandedContacts[product.id]"
              class="contact-info"
            >
              <span class="contact-type">{{ product.contactType }}</span>
              <span class="contact-value">{{ product.contactValue }}</span>
            </div>
            <div v-if="!product.contactType" class="no-contact">
              <span>未留联系方式</span>
            </div>
          </div>
          <button
            v-if="userStore.userInfo?.role === 'admin' || product.sellerId === userStore.userInfo?.id"
            class="btn-delete"
            @click.stop="handleDelete(product)"
          >
            删除
          </button>
        </div>
      </div>
    </div>

    <div class="skeleton-list" v-if="loading">
      <div class="skeleton-card" v-for="n in 6" :key="n">
        <div class="skeleton-image"></div>
        <div class="skeleton-body">
          <div class="skeleton-line skeleton-title"></div>
          <div class="skeleton-line skeleton-price"></div>
        </div>
      </div>
    </div>

    <div class="empty-state" v-if="!loading && !error && products.length === 0">
      <div class="empty-icon">📦</div>
      <p>还没有商品，快去发布第一个吧！</p>
      <router-link to="/publish" class="go-publish-btn">去发布</router-link>
    </div>

    <div class="empty-state" v-if="!loading && !error && products.length > 0 && filteredProducts.length === 0">
      <div class="empty-icon">🔍</div>
      <p>没有找到匹配的商品</p>
      <p class="empty-hint">尝试更换筛选条件或搜索关键词</p>
    </div>

    <div class="error-state" v-if="!loading && error">
      <p>{{ error }}</p>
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
  gap: 20px;
  margin-bottom: 30px;
}

.page-header h1 {
  margin: 0;
  color: #E6EDF3;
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

.goods-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 25px;
}

.goods-card {
  background: #161B22;
  border: 1px solid #30363D;
  border-radius: 12px;
  overflow: hidden;
  transition: transform 0.2s, box-shadow 0.2s;
  cursor: pointer;
}

.goods-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.4);
  background: #1C2333;
}

.card-image {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;
  background: #0D1117;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.category-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 4px 10px;
  background: rgba(0, 0, 0, 0.7);
  color: #E6EDF3;
  font-size: 12px;
  border-radius: 4px;
}

.card-body {
  padding: 15px;
}

.card-title {
  font-size: 15px;
  color: #E6EDF3;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-price {
  font-size: 18px;
  font-weight: bold;
  color: #F85149;
  margin: 0 0 12px 0;
}

.card-contact {
  border-top: 1px solid #30363D;
  padding-top: 10px;
}

.contact-toggle {
  display: flex;
  align-items: center;
  gap: 6px;
  width: 100%;
  padding: 8px 0;
  background: none;
  border: none;
  color: #8B949E;
  font-size: 13px;
  cursor: pointer;
  transition: color 0.2s;
}

.contact-toggle:hover {
  color: #4D6BFE;
}

.arrow {
  margin-left: auto;
  transition: transform 0.3s;
  font-size: 12px;
}

.arrow.open {
  transform: rotate(180deg);
}

.contact-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  margin-top: 4px;
  background: rgba(77, 107, 254, 0.1);
  border-radius: 6px;
  animation: slideDown 0.3s ease;
}

.contact-type {
  font-size: 12px;
  color: #4D6BFE;
  font-weight: 500;
  padding: 2px 8px;
  background: rgba(77, 107, 254, 0.15);
  border-radius: 4px;
}

.contact-value {
  font-size: 13px;
  color: #E6EDF3;
  word-break: break-all;
}

.no-contact {
  padding: 8px 0;
  font-size: 13px;
  color: #6E7681;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.skeleton-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 25px;
}

.skeleton-card {
  background: #161B22;
  border-radius: 12px;
  overflow: hidden;
}

.skeleton-image {
  width: 100%;
  height: 200px;
  background: linear-gradient(90deg, #1C2333 25%, #21262D 50%, #1C2333 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-body {
  padding: 15px;
}

.skeleton-line {
  height: 16px;
  background: linear-gradient(90deg, #1C2333 25%, #21262D 50%, #1C2333 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
}

.skeleton-title {
  width: 70%;
  margin-bottom: 10px;
}

.skeleton-price {
  width: 40%;
  height: 20px;
}

@keyframes shimmer {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #8B949E;
}

.empty-icon {
  font-size: 60px;
  margin-bottom: 16px;
}

.empty-state p {
  font-size: 16px;
  margin-bottom: 20px;
}

.empty-hint {
  font-size: 13px !important;
  color: #6E7681;
  margin-top: -12px;
}

.go-publish-btn {
  display: inline-block;
  padding: 10px 24px;
  background: #4D6BFE;
  color: white;
  text-decoration: none;
  border-radius: 6px;
  font-size: 14px;
  transition: background 0.2s;
}

.go-publish-btn:hover {
  background: #3D5BEE;
}

.error-state {
  text-align: center;
  padding: 60px 20px;
  color: #F85149;
  font-size: 15px;
}

.btn-delete {
  margin-top: 10px;
  padding: 6px 16px;
  background: #F85149;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: background 0.2s;
}

.btn-delete:hover {
  background: #da3633;
}
</style>

<style>
img.lazy-placeholder {
  opacity: 0;
  transition: opacity 0.4s ease;
  background: #f0f0f0;
}

img.lazy-loaded {
  opacity: 1;
}
</style>
