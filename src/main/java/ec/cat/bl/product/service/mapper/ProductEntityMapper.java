package ec.cat.bl.product.service.mapper;

import ec.cat.bl.product.domain.Product;
import ec.cat.bl.product.entity.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ProductEntityMapper {

    ProductEntityMapper INSTANCE = Mappers.getMapper(ProductEntityMapper.class);

    ProductEntity toEntity(Product product);

    Product toDomain(ProductEntity productEntity);
}
