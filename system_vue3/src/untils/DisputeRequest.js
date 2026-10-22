import request from "@/API/request";

export const publishDispute = (data) => {
  return request.post("/dispute/publish", data);
};

export const getDisputeList = () => {
  return request.get("/dispute/list");
};

export const getDisputeDetail = (id) => {
  return request.get(`/dispute/detail/${id}`);
};

export const voteDispute = (data) => {
  return request.post("/dispute/vote", data);
};

export const getMyDisputes = () => {
  return request.get("/dispute/my");
};

export const deleteDispute = (id) => {
  return request.delete(`/dispute/delete/${id}`);
};
