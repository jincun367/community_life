package org.test.test1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.test.test1.entity.Product;
import org.test.test1.service.ProductService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@Tag(name = "商品管理模块", description = "商品发布、查询接口")
@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping("/publish")
    @Operation(summary = "发布商品", description = "发布一件新的二手商品")
    public Map<String, Object> publish(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("price") BigDecimal price,
            @RequestParam("category") String category,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "contactType", required = false) String contactType,
            @RequestParam(value = "contactValue", required = false) String contactValue,
            HttpServletRequest request) {

        Map<String, Object> result = new HashMap<>();

        Integer sellerId = (Integer) request.getAttribute("userId");

        if (title == null || title.trim().isEmpty()) {
            result.put("code", 400);
            result.put("msg", "商品标题不能为空");
            return result;
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            result.put("code", 400);
            result.put("msg", "商品价格必须大于0");
            return result;
        }

        if (contactType != null && !contactType.isEmpty()
                && (contactValue == null || contactValue.trim().isEmpty())) {
            result.put("code", 400);
            result.put("msg", "请填写" + contactType + "号");
            return result;
        }

        try {
            boolean success = productService.publish(title, description, price, category, image, sellerId, contactType, contactValue);
            if (success) {
                result.put("code", 200);
                result.put("msg", "发布成功");
            } else {
                result.put("code", 500);
                result.put("msg", "发布失败，请稍后重试");
            }
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    @GetMapping("/list")
    @Operation(summary = "获取在售商品列表", description = "查询所有在售商品")
    public List<Product> list() {
        return productService.findAllOnSale();
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的商品", description = "查询当前用户发布的商品")
    public List<Product> myProducts(HttpServletRequest request) {
        Integer sellerId = (Integer) request.getAttribute("userId");
        return productService.findBySellerId(sellerId);
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "获取商品详情", description = "根据ID查询商品详情")
    public Map<String, Object> detail(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        Product product = productService.findById(id);
        if (product != null) {
            result.put("code", 200);
            result.put("data", product);
        } else {
            result.put("code", 404);
            result.put("msg", "商品不存在");
        }
        return result;
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除商品", description = "删除自己发布的商品，管理员可删除任意商品")
    public Map<String, Object> delete(@PathVariable Integer id, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        try {
            productService.deleteProduct(id, userId, role);
            result.put("code", 200);
            result.put("msg", "删除成功");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("msg", e.getMessage());
        }
        return result;
    }
}