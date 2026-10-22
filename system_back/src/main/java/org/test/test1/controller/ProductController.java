package org.test.test1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.test.test1.common.Result;
import org.test.test1.entity.Product;
import org.test.test1.service.ProductService;

import java.math.BigDecimal;
import java.util.List;

@CrossOrigin(origins = "*")
@Tag(name = "商品管理模块", description = "商品发布、查询接口")
@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping("/publish")
    @Operation(summary = "发布商品", description = "发布一件新的二手商品")
    public Result<Void> publish(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("price") BigDecimal price,
            @RequestParam("category") String category,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "contactType", required = false) String contactType,
            @RequestParam(value = "contactValue", required = false) String contactValue,
            HttpServletRequest request) {

        Integer sellerId = (Integer) request.getAttribute("userId");

        if (title == null || title.trim().isEmpty()) {
            return Result.fail(400, "商品标题不能为空");
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.fail(400, "商品价格必须大于0");
        }

        if (contactType != null && !contactType.isEmpty()
                && (contactValue == null || contactValue.trim().isEmpty())) {
            return Result.fail(400, "请填写" + contactType + "号");
        }

        try {
            boolean success = productService.publish(title, description, price, category, image, sellerId, contactType, contactValue);
            if (success) {
                return Result.ok("发布成功");
            }
            return Result.fail(500, "发布失败，请稍后重试");
        } catch (RuntimeException e) {
            return Result.fail(400, e.getMessage());
        }
    }

    @GetMapping("/list")
    @Operation(summary = "获取在售商品列表", description = "查询所有在售商品")
    public Result<List<Product>> list() {
        return Result.ok(productService.findAllOnSale());
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的商品", description = "查询当前用户发布的商品")
    public Result<List<Product>> myProducts(HttpServletRequest request) {
        Integer sellerId = (Integer) request.getAttribute("userId");
        return Result.ok(productService.findBySellerId(sellerId));
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "获取商品详情", description = "根据ID查询商品详情")
    public Result<Product> detail(@PathVariable Integer id) {
        Product product = productService.findById(id);
        if (product != null) {
            return Result.ok(product);
        }
        return Result.fail(404, "商品不存在");
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除商品", description = "删除自己发布的商品，管理员可删除任意商品")
    public Result<Void> delete(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        try {
            productService.deleteProduct(id, userId, role);
            return Result.ok("删除成功");
        } catch (RuntimeException e) {
            return Result.fail(400, e.getMessage());
        }
    }
}
