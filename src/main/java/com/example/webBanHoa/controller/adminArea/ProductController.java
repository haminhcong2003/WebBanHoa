package com.example.webBanHoa.controller.adminArea;

import com.example.webBanHoa.model.Product;
import com.example.webBanHoa.service.CategoryService;
import com.example.webBanHoa.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
@RequestMapping("/admin/products")
public class ProductController {
    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryService categoryService; // Đảm bảo bạn đã inject CategoryService

    // Display a list of all products
    @GetMapping()
    public String Index(@RequestParam(value = "page", defaultValue = "0") int page,
                        @RequestParam(value = "key", required = false) String key,
                        Model model) {
        int size = 10; // Giá trị mặc định cho kích thước trang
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
        return "/admin/products/list";
    }
    // For adding a new product
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories()); //Load categories
        return "/admin/products/create";
    }
    // Process the form for adding a new product
    @PostMapping("/add")
    public String addProduct(@Valid @ModelAttribute Product product,
                             @RequestParam("file") MultipartFile file,
                             BindingResult result) {
        if (result.hasErrors()) {
            return "/admin/products/create";
        }
        productService.addProduct(product, file);
        return "redirect:/admin/products";
    }
    // For editing a product
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid product Id:" + id));
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAllCategories()); //Load categories
        return "/admin/products/edit";
    }
    // Process the form for updating a product
    @PostMapping("/update/{id}")
    public String updateProduct(@PathVariable Long id,
                                @Valid @ModelAttribute Product product,
                                @RequestParam("file") MultipartFile file,
                                BindingResult result) {
        if (result.hasErrors()) {
            product.setId(id); // keep id in case of errors
            return "/admin/products/edit";
        }
        productService.updateProduct(product, file);
        return "redirect:/admin/products";
    }
    // Handle request to delete a product
    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productService.deleteProductById(id);
        return "redirect:/admin/products";
    }
}