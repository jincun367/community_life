const defaultImage = "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='300' height='200'%3E%3Crect fill='%231E2A3C' width='300' height='200'/%3E%3Ctext fill='%236F7E91' x='50%25' y='50%25' dominant-baseline='middle' text-anchor='middle' font-size='15' font-family='sans-serif'%3E暂无图片%3C/text%3E%3C/svg%3E";

const loadImage = (el, binding) => {
  const src = binding.value;
  if (!src) {
    el.src = defaultImage;
    el.classList.add("lazy-loaded");
    return;
  }

  const img = new Image();
  img.onload = () => {
    el.src = src;
    el.classList.add("lazy-loaded");
  };
  img.onerror = () => {
    el.src = defaultImage;
    el.classList.add("lazy-loaded");
  };
  img.src = src;
};

const observer = new IntersectionObserver(
  (entries) => {
    entries.forEach((entry) => {
      if (entry.isIntersecting) {
        const el = entry.target;
        const src = el._lazySrc;
        loadImage(el, { value: src });
        observer.unobserve(el);
      }
    });
  },
  {
    rootMargin: "100px",
    threshold: 0.01
  }
);

export default {
  mounted(el, binding) {
    el._lazySrc = binding.value;
    el.classList.add("lazy-placeholder");

    if (el.src) {
      el.src = "";
    }

    observer.observe(el);
  },

  updated(el, binding) {
    if (el._lazySrc !== binding.value) {
      el._lazySrc = binding.value;
      el.classList.remove("lazy-loaded");
      el.classList.add("lazy-placeholder");
      observer.unobserve(el);
      observer.observe(el);
    }
  },

  unmounted(el) {
    observer.unobserve(el);
  }
};
