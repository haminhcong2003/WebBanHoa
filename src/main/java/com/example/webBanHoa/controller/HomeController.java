package com.example.webBanHoa.controller;

import com.example.webBanHoa.model.Category;
import com.example.webBanHoa.model.Product;
import com.example.webBanHoa.service.CategoryService;
import com.example.webBanHoa.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {
    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryService categoryService;

    @GetMapping("/home")
    public String Index(@RequestParam(value = "page", defaultValue = "0") int page,
                        @RequestParam(value = "key", required = false) String key,
                        Model model) {
        int size = 6; // Giá trị mặc định cho kích thước trang
        Page<Product> productPage;
        if (key != null) {
            productPage = productService.search(key, page, size);
            model.addAttribute("key", key);
        } else {
            productPage = productService.getAllProducts(page, size);
        }
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        return "home/index";
    }

    //phân loại sản phẩm theo danh mục
//    @GetMapping("/category/{categoryId}")
//    public String showProductsByCategory(@PathVariable Long categoryId,
//                                         Model model) {
//        Category category = categoryService.getCategoryById(categoryId)
//                .orElseThrow(() -> new IllegalArgumentException("Invalid category Id:" + categoryId));
//
//        List<Product> products = productService.getProductsByCategory(category);
//
//        model.addAttribute("category", category);
//        model.addAttribute("products", products);
//
//        return "home/products-by-category";
//    }
    @GetMapping("/category/{categoryId}")
    public String showProductsByCategory(@PathVariable Long categoryId,
                                         @RequestParam(value = "page", defaultValue = "0") int page,
                                         Model model) {
        int size = 6; // Giá trị mặc định cho kích thước trang
        Category category = categoryService.getCategoryById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid category Id:" + categoryId));

        Page<Product> productPage = productService.getProductsByCategory(category, page, size);

        model.addAttribute("category", category);
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());

        return "home/products-by-category";
    }
}
