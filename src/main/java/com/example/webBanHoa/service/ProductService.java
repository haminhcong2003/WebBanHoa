package com.example.webBanHoa.service;

import com.example.webBanHoa.model.Category;
import com.example.webBanHoa.model.Product;
import com.example.webBanHoa.repository.ProductRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {
    private final ProductRepository productRepository;
    private final String uploadDir = "K:\\brr\\Java\\webBanHoa\\src\\main\\resources\\static\\image";
    // Retrieve all products from the database
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    // Retrieve a product by its id
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }
    // Add a new product to the database
//    public Product addProduct(@Valid Product product) {
//        return productRepository.save(product);
//    }
    public Product addProduct(@Valid Product product, MultipartFile file) {
        if (!file.isEmpty()) {
            String imagePath = saveFile(file);
            product.setImage(imagePath);
        }
        return productRepository.save(product);
    }
    // Update an existing product
    public Product updateProduct(@NotNull Product product, MultipartFile file) {
        Product existingProduct = productRepository.findById(product.getId())
                .orElseThrow(() -> new IllegalStateException("Product with ID " +
                        product.getId() + " does not exist."));

        existingProduct.setName(product.getName());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setCategory(product.getCategory());

        if (!file.isEmpty()) {
            String imagePath = saveFile(file);
            existingProduct.setImage(imagePath);
        }

        return productRepository.save(existingProduct);
    }

    // Delete a product by its id
    public void deleteProductById(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalStateException("Sản phẩm không tồn tại.");
        }
        productRepository.deleteById(id);
    }

    private String saveFile(MultipartFile file) {
        try {
            Path uploadPath = Paths.get(uploadDir);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String fileName = file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            file.transferTo(filePath.toFile());

            return "/image/" + fileName; // return the relative path
        } catch (IOException e) {
            throw new RuntimeException("Không thể lưu ảnh. Lỗi: " + e.getMessage());
        }
    }

//    public List<Product> search(String key) {
//        return productRepository.searchByProduct(key);
//    }
    public Page<Product> search(String key, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.searchByProduct(key, pageable);
    }
//phân loại sp
//    public List<Product> getProductsByCategory(Category category) {
//        return productRepository.findByCategory(category);
//    }
    public Page<Product> getProductsByCategory(Category category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.findByCategory(category, pageable);
    }

//phân trang
    public Page<Product> getAllProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.findAll(pageable);
    }
}
