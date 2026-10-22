package org.test.test1.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.test.test1.config.AppUploadProperties;
import org.test.test1.entity.Product;
import org.test.test1.mapper.ProductMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private AppUploadProperties uploadProperties;

    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList(".jpg", ".jpeg", ".png"));
    private static final Set<String> ALLOWED_MIME_TYPES = new HashSet<>(Arrays.asList("image/jpeg", "image/png"));
    private static final long MAX_FILE_SIZE = 100L * 1024 * 1024;

    public boolean publish(String title, String description, BigDecimal price, String category,
                           MultipartFile image, Integer sellerId, String contactType, String contactValue) {
        Product product = new Product();
        product.setTitle(title);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setSellerId(sellerId);
        product.setStatus("在售");
        product.setContactType(contactType);
        product.setContactValue(contactValue);

        if (image != null && !image.isEmpty()) {
            String imageUrl = saveImage(image);
            product.setImageUrl(imageUrl);
        }

        return productMapper.insert(product) > 0;
    }

    public List<Product> findBySellerId(Integer sellerId) {
        return productMapper.findBySellerId(sellerId);
    }

    public List<Product> findAllOnSale() {
        return productMapper.findAllOnSale();
    }

    public Product findById(Integer id) {
        return productMapper.findById(id);
    }

    private String saveImage(MultipartFile file) {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("图片大小不能超过100MB");
        }

        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }

        if (!ALLOWED_EXTENSIONS.contains(suffix)) {
            throw new RuntimeException("只支持 jpg、png 格式的图片");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType)) {
            throw new RuntimeException("只支持 jpg、png 格式的图片");
        }

        Path productsDir = uploadProperties.productsDir();
        try {
            Files.createDirectories(productsDir);
        } catch (IOException e) {
            throw new RuntimeException("创建上传目录失败", e);
        }

        String newFilename = UUID.randomUUID().toString() + suffix;

        try {
            Path dest = productsDir.resolve(newFilename);
            file.transferTo(dest);
            return "/uploads/products/" + newFilename;
        } catch (IOException e) {
            throw new RuntimeException("图片保存失败", e);
        }
    }

    public boolean deleteProduct(Integer productId, Integer userId, String role) {
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        if (!"admin".equals(role) && !product.getSellerId().equals(userId)) {
            throw new RuntimeException("无权删除他人商品");
        }
        return productMapper.deleteById(productId) > 0;
    }
}