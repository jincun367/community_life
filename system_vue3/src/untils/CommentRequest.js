import request from "@/API/request";

export const publishComment = (data) => {
  return request.post("/comment/publish", data);
};

export const getCommentList = (postId) => {
  return request.get(`/comment/list/${postId}`);
};

export const deleteComment = (id) => {
  return request.delete(`/comment/delete/${id}`);
};
