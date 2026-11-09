package com.learnStore.store.products;

import com.learnStore.store.carts.ProductDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(source = "category.id", target = "categoryId")
    ProductDto toProductDto(Product product);

    Product toEntity(ProductDto productDto);
    @Mapping(target = "id", ignore = true)
    void update(@MappingTarget Product product, ProductDto productDto);

}
