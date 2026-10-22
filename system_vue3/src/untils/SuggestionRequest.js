import request from "@/API/request";

export const sendSuggestion = (content) => {
  const params = new URLSearchParams();
  params.append("content", content);
  return request.post("/suggestion/send", params);
};
