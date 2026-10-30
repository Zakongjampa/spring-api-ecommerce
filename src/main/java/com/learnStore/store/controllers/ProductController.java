package com.learnStore.store.controllers;

import com.learnStore.store.dto.ProductDto;
import com.learnStore.store.entities.Category;
import com.learnStore.store.entities.Product;
import com.learnStore.store.mappers.ProductMapper;
import com.learnStore.store.repositories.CategoryRepository;
import com.learnStore.store.repositories.ProductRepository;
import com.learnStore.store.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/products")
public class ProductController {
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    ProductRepository productRepository;
    ProductMapper productMapper;

    @GetMapping
    public List<ProductDto> getAllProducts(
            @RequestParam(required = false, name = "categoryId") Byte categoryId){
        List<Product> products;
        if(categoryId != null){

            products= productRepository.findByCategoryId(categoryId);
        }else{
            products = productRepository.findAll();
        }
        return products.stream().map(product -> productMapper.toProductDto(product)).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable Long id){
        var product= productRepository.findById(id).orElse(null);
        if(product == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(productMapper.toProductDto(product));
    }

    // Create a Product
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(
            @RequestBody ProductDto request, UriComponentsBuilder uriComponentsBuilder){
        byte categoryId = request.getCategoryId();
        var category = categoryRepository.findById(categoryId).orElse(null);
        if (category == null){
            return ResponseEntity.badRequest().build();
        }

        Product product = productMapper.toEntity(request);
        product.setCategory(category);
        productRepository.save(product);
        request.setId(product.getId());

        var uri = uriComponentsBuilder.path("/products/{id}").buildAndExpand(request.getId()).toUri();
        return ResponseEntity.created(uri).build();
    }

    // Updating a product
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable(name="id") Long id,
            @RequestBody ProductDto request){
        var product = productRepository.findById(id).orElse(null);
        if (product == null){
            return ResponseEntity.notFound().build();
        }

        Category category = categoryRepository.findById(request.getCategoryId()).orElse(null);
        if (category == null){
            return ResponseEntity.badRequest().build();
        }
        productMapper.update(product, request);
        request.setId(product.getId());
        product.setCategory(category);
        productRepository.save(product);
        return ResponseEntity.ok(request);

    }

    // Deleting a Product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable(name = "id") Long id
    ){
       var product =  productRepository.findById(id).orElse(null);
       if (product == null){
           return ResponseEntity.notFound().build();
       }
       productRepository.delete(product);
       return ResponseEntity.noContent().build();
    }

}
