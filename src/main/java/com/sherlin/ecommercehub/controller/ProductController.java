package com.sherlin.ecommercehub.controller;

import com.sherlin.ecommercehub.dto.ProductRequest;
import com.sherlin.ecommercehub.dto.ProductResponse;
import com.sherlin.ecommercehub.entity.Product;
import com.sherlin.ecommercehub.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService){
        this.productService=productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest productRequest){

        ProductResponse response=productService.createProduct(productRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(@RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "10") int size,@RequestParam(defaultValue = "createdAt") String sortBy,@RequestParam(defaultValue = "desc") String direction,@RequestParam(required = false) String keyword){

        if(page<0 || size<1 || size>100){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"Page must be >=0 and size must be between 1 and 100"
            );
        }


        Page<ProductResponse> products=productService.getAllProducts(page,size,sortBy,direction,keyword);

        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id){

        ProductResponse product=productService.getProductById(id);

        return ResponseEntity.ok(product);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id,@Valid @RequestBody ProductRequest request){

        ProductResponse updatedProduct=productService.updateProduct(id,request);

        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id){

        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }
}
