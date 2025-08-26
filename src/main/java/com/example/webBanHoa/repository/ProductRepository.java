package com.example.webBanHoa.repository;

import com.example.webBanHoa.model.Category;
import com.example.webBanHoa.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :key, '%'))")
    Page<Product> searchByProduct(@Param("key") String key, Pageable pageable);
//    List<Product> searchByProduct(@Param("key") String key);

    Page<Product> findByCategory(Category category, Pageable pageable);
    //List<Product> findByCategory(Category category);

    Page<Product> findAll(Pageable pageable);
}
