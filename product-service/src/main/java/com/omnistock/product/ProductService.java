package com.omnistock.product;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) 
    {
        this.repository = repository;
    }

    public List<Product> findAll() 
    {
        return repository.findAll();
    }

    public Product findById(int id) 
    {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found"
                        )
                );
    }

    public Product create(ProductRequest request) 
   {
        Product product = new Product(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getCategory()
        );

        return repository.save(product);
    }

    public Product update(int id, ProductRequest request) {
        Product product = findById(id);

        product.update(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getCategory()
        );

        return repository.save(product);
    }

    public void delete(int id) {
        Product product = findById(id);
        repository.delete(product);
    }
}
