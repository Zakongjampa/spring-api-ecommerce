package com.learnStore.store.mappers;

import com.learnStore.store.dto.ProductDto;
import com.learnStore.store.entities.Product;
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
