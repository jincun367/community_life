import request from "@/API/request";

export const publishProduct = (formData) => {
  return request.post("/product/publish", formData, {
    headers: {
      "Content-Type": "multipart/form-data"
    }
  });
};

export const getProductList = () => {
  return request.get("/product/list");
};

export const getMyProducts = () => {
  return request.get("/product/my");
};

export const getProductDetail = (id) => {
  return request.get(`/product/detail/${id}`);
};

export const deleteProduct = (id) => {
  return request.delete(`/product/delete/${id}`);
};
