import request from "@/API/request";

export const sendSuggestion = (content) => {
  return request.post("/suggestion/send", { content });
};
