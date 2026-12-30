package ec.cat.bl.product.controller;

import ec.cat.bl.product.domain.Product;
import ec.cat.bl.product.service.CreateResult;
import ec.cat.bl.product.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<Product> create(
            @Validated({Default.class, Product.OnCreate.class}) @RequestBody Product product) {
        CreateResult result = productService.create(product);
        if (result.created()) {
            URI location = URI.create("/products/" + result.product().getId());
            return ResponseEntity.created(location).body(result.product());
        }
        return ResponseEntity.ok(result.product());
    }

    @GetMapping
    public List<Product> findAll() {
        return productService.findAll();
    }

    @GetMapping("/{id}")
    public Product findById(@PathVariable String id) {
        return productService.findById(id);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable String id, @Valid @RequestBody Product product) {
        return productService.update(id, product);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        productService.delete(id);
    }

}
