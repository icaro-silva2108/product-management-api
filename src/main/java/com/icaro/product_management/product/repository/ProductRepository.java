package com.icaro.product_management.product.repository;

import com.icaro.product_management.product.model.Product;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {}