package com.example.seckill.controller;

import com.example.seckill.entity.Category;
import com.example.seckill.entity.Product;
import com.example.seckill.repository.CategoryRepository;
import com.example.seckill.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品分类控制器
 */
@RestController
@RequestMapping("/api")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryController(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    /** 获取所有启用的分类 */
    @GetMapping("/categories")
    public List<Category> getCategories() {
        return categoryRepository.findByStatusOrderBySortOrderDesc(1);
    }

    /** 根据分类获取商品列表 */
    @GetMapping("/categories/{id}/products")
    public List<Product> getProductsByCategory(@PathVariable Long id) {
        return productRepository.findByCategoryIdAndStatusOrderByCreatedAtDesc(id, 1);
    }

    /** 管理员：获取所有分类 */
    @GetMapping("/admin/categories")
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /** 管理员：新增分类 */
    @PostMapping("/admin/categories")
    public ResponseEntity<?> createCategory(@RequestBody Category category) {
        category.setId(null);
        Category saved = categoryRepository.save(category);
        return ResponseEntity.ok(saved);
    }

    /** 管理员：更新分类 */
    @PutMapping("/admin/categories/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        return categoryRepository.findById(id)
                .map(existing -> {
                    existing.setName(category.getName());
                    existing.setIcon(category.getIcon());
                    existing.setSortOrder(category.getSortOrder());
                    existing.setStatus(category.getStatus());
                    return ResponseEntity.ok(categoryRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /** 管理员：删除分类 */
    @DeleteMapping("/admin/categories/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        if (categoryRepository.existsById(id)) {
            categoryRepository.deleteById(id);
            Map<String, String> resp = new HashMap<>();
            resp.put("message", "删除成功");
            return ResponseEntity.ok(resp);
        }
        return ResponseEntity.notFound().build();
    }
}
