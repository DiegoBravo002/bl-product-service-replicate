package ec.cat.bl.product.service;

import ec.cat.bl.product.domain.Product;

public record CreateResult(Product product, boolean created) {
}
