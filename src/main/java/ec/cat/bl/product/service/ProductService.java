package ec.cat.bl.product.service;

import ec.cat.bl.product.domain.Product;

import java.util.List;

public interface ProductService {

    CreateResult create(Product product);

    List<Product> findAll();

    Product findById(String id);

    Product update(String id, Product product);

    void delete(String id);

}
