package com.codewithmosh.store.controller;

import com.codewithmosh.store.dtos.ProductDTO;
import com.codewithmosh.store.entities.Product;
import com.codewithmosh.store.mappers.ProductMapper;
import com.codewithmosh.store.repositories.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/Products")
public class ProductController {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;


    public ProductController(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @GetMapping("")
    public List<ProductDTO> getAllProducts(@RequestParam(required = false ) Byte categoryId){
        if (categoryId != null) {
            return productRepository.findAllByCategory_Id(categoryId).stream().
                    map(product -> productMapper.totDTO(product)).toList();
        }
        return productRepository.findAll().stream()
                .map(product -> productMapper.totDTO(product)).toList();
    }

    @GetMapping("/{id}") //Gia tri id o day phai giong
    //ten cua PathVariable
    public ResponseEntity<ProductDTO> getProductbyId(@PathVariable Long id){
        var product = productRepository.findById(id).orElse(null);
        if(product == null){
           return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(productMapper.totDTO(product));

        //PathVariable , hoat dong nhu 1 phan rieng le , sau dau /
        //RequestParam , hoat dong phu thuoc , sau dau ?
    }

}
