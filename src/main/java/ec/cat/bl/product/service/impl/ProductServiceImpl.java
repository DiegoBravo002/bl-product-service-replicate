package ec.cat.bl.product.service.impl;

import ec.cat.bl.product.domain.Product;
import ec.cat.bl.product.entity.ProductEntity;
import ec.cat.bl.product.repository.ProductEntityRepository;
import ec.cat.bl.product.service.CreateResult;
import ec.cat.bl.product.service.ProductService;
import ec.cat.bl.product.service.mapper.ProductEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductEntityRepository productEntityRepository;
    private final ProductEntityMapper mapper = ProductEntityMapper.INSTANCE;

    @Override
    @Transactional
    public CreateResult create(Product product) {
        Optional<ProductEntity> found = productEntityRepository.findById(product.getId());

        if (found.isEmpty()) {
            ProductEntity saved = productEntityRepository.save(mapper.toEntity(product));
            return new CreateResult(mapper.toDomain(saved), true);
        }

        Product existing = mapper.toDomain(found.get());
        if (!sameData(existing, product)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un producto con ese id y datos distintos");
        }
        return new CreateResult(existing, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productEntityRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Product findById(String id) {
        return productEntityRepository.findById(id)
                .map(mapper::toDomain)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "El producto no existe"));
    }

    @Override
    @Transactional
    public Product update(String id, Product product) {
        ProductEntity existing = productEntityRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "El producto no existe"));

        existing.setNombre(product.getNombre());
        existing.setDescripcion(product.getDescripcion());
        existing.setPrecio(product.getPrecio());
        existing.setStock(product.getStock());

        ProductEntity updated = productEntityRepository.save(existing);
        return mapper.toDomain(updated);
    }

    @Override
    @Transactional
    public void delete(String id) {
        if (!productEntityRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "El producto no existe");
        }
        productEntityRepository.deleteById(id);
    }

    private boolean sameData(Product a, Product b) {
        return Objects.equals(a.getNombre(), b.getNombre())
                && Objects.equals(a.getDescripcion(), b.getDescripcion())
                && a.getPrecio().compareTo(b.getPrecio()) == 0
                && Objects.equals(a.getStock(), b.getStock());
    }

}
