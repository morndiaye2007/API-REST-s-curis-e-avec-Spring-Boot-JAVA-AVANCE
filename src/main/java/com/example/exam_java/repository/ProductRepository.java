package com.example.exam_java.repository;

import com.example.exam_java.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository JPA pour la gestion des produits.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
