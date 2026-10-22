import request from "@/API/request";

export const getUserInfo = () => {
  return request.get("/user/info");
};

export const updateUserInfo = (data) => {
  return request.put("/user/update", data);
};

export const updatePassword = (data) => {
  return request.put("/user/password", data);
};
