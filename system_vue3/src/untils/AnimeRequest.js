import request from "@/API/request";

export const getAnimeList = () => {
  return request.get("/anime/list");
};
