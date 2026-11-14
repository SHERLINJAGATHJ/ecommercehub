package com.sherlin.ecommercehub.service;

import com.sherlin.ecommercehub.dto.ProductRequest;
import com.sherlin.ecommercehub.dto.ProductResponse;
import com.sherlin.ecommercehub.entity.Product;
import com.sherlin.ecommercehub.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository){
       this.productRepository=productRepository;
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request){
        Product product=new Product(
                request.name(),
                request.description(),
                request.price(),
                request.stockQuantity()
        );

        Product savedProduct=productRepository.save(product);
        return mapToResponse(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id){
        Product product=productRepository.findById(id)
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with ID:"+id
                        ));
        return mapToResponse(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(int page,int size,String sortBy,String direction,String keyword){

        List<String> allowedSortFields=List.of("id","name","price","createdAt");

        if(!allowedSortFields.contains(sortBy)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid sort field:"+ sortBy);
        }

        Sort.Direction sortDirection=Sort.Direction.fromOptionalString(direction)
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid sort direction:"+ direction
                ));

        Sort sort=Sort.by(sortDirection,sortBy);

        Pageable pageable= PageRequest.of(page,size,sort);

        Page<Product> products;

        if(keyword!=null && !keyword.isBlank()){
            products=productRepository.findByActiveTrueAndNameContainingIgnoreCase(keyword.trim(),pageable);
        }
        else{
            products=productRepository.findByActiveTrue(pageable);
        }

        return products.map(this::mapToResponse);
    }

    @Transactional
    public ProductResponse updateProduct(Long id,ProductRequest request){

        Product product=productRepository.findById(id)
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with ID:"+id
                ));

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());

        Product updatedProduct=productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id){

        Product product=productRepository.findById(id)
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with ID:"+id
                ));

        product.setActive(false);

        productRepository.save(product);
    }

    public ProductResponse mapToResponse(Product product){
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
                );
    }


}
