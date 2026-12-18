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
  } catch {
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
  <section class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">生活集市</h1>
        <p class="page-sub">摊位都亮着灯，挑件合眼缘的带走。</p>
      </div>
      <button class="btn btn-ghost btn-sm" v-if="error" @click="loadProducts">重新加载</button>
    </div>

    <template v-if="!loading && !error && products.length > 0">
      <div class="filter-bar">
        <div class="search-box">
          <svg class="search-icon" viewBox="0 0 24 24" width="16" height="16" aria-hidden="true">
            <circle cx="11" cy="11" r="7" fill="none" stroke="currentColor" stroke-width="2" />
            <path d="m20 20-3.5-3.5" stroke="currentColor" stroke-width="2" stroke-linecap="round" />
          </svg>
          <input
            v-model="searchKeyword"
            type="text"
            placeholder="搜索好物名称..."
            aria-label="搜索商品名称"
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
        <div class="chip-row" role="group" aria-label="商品分类">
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
        共 <span class="count">{{ filteredProducts.length }}</span> 件好物
        <span v-if="activeCategory !== '全部' || searchKeyword">（已筛选）</span>
      </p>
    </template>

    <div class="goods-list" v-if="!loading && !error && filteredProducts.length > 0">
      <article class="goods-card" v-for="product in filteredProducts" :key="product.id">
        <div class="card-image">
          <img v-lazy="getImageUrl(product.imageUrl)" :alt="product.title" />
          <span class="category-tag" v-if="product.category">{{ product.category }}</span>
        </div>
        <div class="card-body">
          <h3 class="card-title" :title="product.title">{{ product.title }}</h3>
          <p class="card-price">￥{{ formatPrice(product.price) }}</p>
          <div class="card-contact">
            <button
              v-if="product.contactType"
              type="button"
              class="contact-toggle"
              :aria-expanded="!!expandedContacts[product.id]"
              @click.stop="toggleContact(product.id)"
            >
              <span aria-hidden="true">{{ contactIcon(product.contactType) }}</span>
              <span>{{ expandedContacts[product.id] ? "收起联系方式" : "查看联系方式" }}</span>
              <span class="arrow" :class="{ open: expandedContacts[product.id] }" aria-hidden="true">▾</span>
            </button>
            <div
              v-if="product.contactType && expandedContacts[product.id]"
              class="contact-info"
            >
              <span class="contact-type">{{ product.contactType }}</span>
              <span class="contact-value">{{ product.contactValue }}</span>
            </div>
            <div v-if="!product.contactType" class="no-contact">未留联系方式</div>
          </div>
          <button
            v-if="userStore.userInfo?.role === 'admin' || product.sellerId === userStore.userInfo?.id"
            type="button"
            class="btn btn-danger btn-sm btn-delete"
            @click.stop="handleDelete(product)"
          >
            删除
          </button>
        </div>
      </article>
    </div>

    <div class="goods-list" v-if="loading" aria-hidden="true">
      <div class="skeleton-card" v-for="n in 6" :key="n">
        <div class="skeleton skeleton-image"></div>
        <div class="skeleton-body">
          <div class="skeleton skeleton-line skeleton-title"></div>
          <div class="skeleton skeleton-line skeleton-price"></div>
        </div>
      </div>
    </div>

    <div class="state" v-if="!loading && !error && products.length === 0">
      <div class="empty-lantern" aria-hidden="true">🏮</div>
      <p class="state-title">集市还没开张</p>
      <p class="state-desc">发布第一件闲置好物，让摊位亮起来。</p>
      <router-link to="/publish" class="btn btn-primary">去发布好物</router-link>
    </div>

    <div class="state" v-if="!loading && !error && products.length > 0 && filteredProducts.length === 0">
      <div class="empty-lantern" aria-hidden="true">🔍</div>
      <p class="state-title">没有找到匹配的好物</p>
      <p class="state-desc">换个关键词，或切回「全部」分类看看。</p>
      <button type="button" class="btn btn-ghost" @click="clearSearch(); selectCategory('全部')">
        清除筛选
      </button>
    </div>

    <div class="state" v-if="!loading && error">
      <p class="state-title error-title">{{ error }}</p>
      <p class="state-desc">检查一下网络或后端服务，再试一次。</p>
      <button type="button" class="btn btn-primary" @click="loadProducts">重新加载</button>
    </div>
  </section>
</template>

<style scoped>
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

.goods-list {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 22px;
}

.goods-card {
  position: relative;
  display: flex;
  flex-direction: column;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
  overflow: hidden;
  transition: border-color 0.18s ease, transform 0.18s ease, background-color 0.18s ease;
}

/* 摊位门头 */
.goods-card::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: var(--orange);
  opacity: 0.75;
  z-index: 1;
}

.goods-card:hover {
  border-color: var(--line-strong);
  background: var(--surface-2);
  transform: translateY(-3px);
}

.card-image {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 10;
  overflow: hidden;
  background: var(--well);
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

img.lazy-placeholder {
  opacity: 0;
  transition: opacity 0.4s ease;
  background: var(--well);
}

img.lazy-loaded {
  opacity: 1;
}

.category-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 3px 10px;
  background: rgba(10, 16, 25, 0.82);
  border: 1px solid var(--line);
  color: var(--orange-bright);
  font-size: 12px;
  border-radius: 999px;
}

.card-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 16px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-price {
  margin: 6px 0 12px;
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 700;
  color: var(--orange);
  font-variant-numeric: tabular-nums;
}

.card-contact {
  border-top: 1px solid var(--line);
  padding-top: 10px;
}

.contact-toggle {
  display: flex;
  align-items: center;
  gap: 6px;
  width: 100%;
  padding: 6px 0;
  background: none;
  border: none;
  color: var(--muted);
  font-size: 13px;
  text-align: left;
  transition: color 0.15s ease;
}

.contact-toggle:hover {
  color: var(--orange-bright);
}

.arrow {
  margin-left: auto;
  font-size: 12px;
  transition: transform 0.2s ease;
}

.arrow.open {
  transform: rotate(180deg);
}

.contact-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  margin-top: 4px;
  background: var(--orange-soft);
  border-radius: 8px;
}

.contact-type {
  font-size: 12px;
  font-weight: 600;
  color: var(--orange-bright);
  white-space: nowrap;
}

.contact-value {
  font-size: 13px;
  color: var(--text);
  word-break: break-all;
}

.no-contact {
  padding: 6px 0;
  font-size: 13px;
  color: var(--faint);
}

.btn-delete {
  margin-top: 12px;
  align-self: flex-start;
}

.skeleton-card {
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
  overflow: hidden;
}

.skeleton-image {
  width: 100%;
  aspect-ratio: 16 / 10;
  border-radius: 0;
}

.skeleton-body {
  padding: 16px;
}

.skeleton-line {
  height: 14px;
}

.skeleton-title {
  width: 70%;
  margin-bottom: 12px;
}

.skeleton-price {
  width: 40%;
  height: 20px;
}

.empty-lantern {
  font-size: 44px;
  margin-bottom: 14px;
  filter: saturate(0.85);
}

.error-title {
  color: var(--red);
}

@media (max-width: 1000px) {
  .goods-list {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 600px) {
  .goods-list {
    grid-template-columns: 1fr;
  }

  .search-box {
    max-width: none;
  }
}
</style>
