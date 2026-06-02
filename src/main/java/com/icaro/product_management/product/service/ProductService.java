package com.icaro.product_management.product.service;

import com.icaro.product_management.category.dtos.CategoryResponseDTO;
import com.icaro.product_management.category.model.Category;
import com.icaro.product_management.category.repository.CategoryRepository;
import com.icaro.product_management.exceptions.ProductAlreadyExistsException;
import com.icaro.product_management.exceptions.ResourceNotFoundException;
import com.icaro.product_management.product.dtos.ProductRequestDTO;
import com.icaro.product_management.product.dtos.ProductResponseDTO;
import com.icaro.product_management.product.model.Product;
import com.icaro.product_management.product.repository.ProductRepository;
import com.icaro.product_management.product.specs.ProductSpecification;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    private ProductResponseDTO toResponseDto(Product product) {

        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                new CategoryResponseDTO(
                        product.getCategory().getId(),
                        product.getCategory().getName(),
                        product.getCategory().getCreatedAt()
                ),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    public ProductResponseDTO createProduct(ProductRequestDTO requestDTO) {

        Category category = categoryRepository.findById(requestDTO.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("category not found"));

        if (productRepository.existsByName(requestDTO.name())) {
            throw new ProductAlreadyExistsException("already exists a product with this name");
        }

        Product product = new Product(
                requestDTO.name(),
                requestDTO.description(),
                requestDTO.price(),
                requestDTO.stock(),
                category
        );

        Product savedProduct = productRepository.save(product);
        return toResponseDto(savedProduct);
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> listAllProducts(
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {

        Specification<Product> spec = Specification.unrestricted();

        if (categoryId != null) {

            spec = spec.and(ProductSpecification.hasCategory(categoryId));
        }
        if (minPrice != null) {

            spec = spec.and(ProductSpecification.hasMinPrice(minPrice));
        }
        if (maxPrice != null) {

            spec = spec.and(ProductSpecification.hasMaxPrice(maxPrice));
        }

        return productRepository.findAll(spec).stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO findProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("product not found"));

        return toResponseDto(product);
    }

    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO requestDTO) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("product not found"));

        Product existing = productRepository.findByName(requestDTO.name())
                .orElse(null);

        if (existing != null && !product.getId().equals(existing.getId())) {

            throw new ProductAlreadyExistsException("already exists a product with this name");
        }

        Category category = categoryRepository.findById(requestDTO.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("category not found"));

        product.setName(requestDTO.name());
        product.setDescription(requestDTO.description());
        product.setPrice(requestDTO.price());
        product.setStock(requestDTO.stock());
        product.setCategory(category);

        Product productSaved = productRepository.save(product);
        return toResponseDto(productSaved);
    }

    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("product not found"));

        productRepository.delete(product);
    }
}