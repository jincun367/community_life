import request from "@/API/request";

export const publishPost = (data) => {
  return request.post("/post/publish", data, {
    headers: {
      "Content-Type": "application/x-www-form-urlencoded"
    }
  });
};

export const getPostList = (category) => {
  const params = category ? { category } : {};
  return request.get("/post/list", { params });
};

export const getPostDetail = (id) => {
  return request.get(`/post/detail/${id}`);
};

export const getMyPosts = () => {
  return request.get("/post/my");
};

export const likePost = (id) => {
  return request.post(`/post/like/${id}`);
};

export const unlikePost = (id) => {
  return request.post(`/post/unlike/${id}`);
};

export const deletePost = (id) => {
  return request.delete(`/post/delete/${id}`);
};
