package com.example.order_flow.service;

import com.example.order_flow.dto.product.CreateProductDto;
import com.example.order_flow.dto.product.ProductDetailResponseDto;
import com.example.order_flow.dto.product.UpdateProductNamePriceDto;
import com.example.order_flow.dto.product.UpdateProductStatusDto;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.ProductExistsException;
import com.example.order_flow.exceptions.ProductHasNoInventoryException;
import com.example.order_flow.exceptions.ProductNotAvailableException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.mapper.ProductMapper;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.validation.ProductValidation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    @Autowired
    public ProductService(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    //create product - *
    public Integer createProduct(CreateProductDto productDto){

        Product entity = ProductMapper.createDtoToProduct(productDto);

        try {
            return productRepository.save(entity).getProductId();
        }
        catch (DuplicateKeyException e){
            throw new ProductExistsException("Product name already exists!", e);
        }
    }

    //get product by id
    public ProductDetailResponseDto getProductById(Integer productId)
    {
        Product founded = productRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);

        return ProductMapper.productToDetailDto(founded);
    }

    //get all products
    public PagedModel<ProductDetailResponseDto> getAllProducts(ProductStatus status,
            Pageable pageable)
    {
        Pageable fixed = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "productId"));

        Page<Product> page = (status == null)
                ? productRepository.findAll(fixed)
                : productRepository.findByStatus(status, fixed);

        return new PagedModel<>(page.map(ProductMapper::productToDetailDto));
    }

    //update name & current price
    public void updateNamePrice(Integer productId, UpdateProductNamePriceDto updateDto){

        int changed;
        try {
            changed = productRepository.updateProductNamePrice(productId, updateDto.getName(),
                    updateDto.getNewPrice());
        }
        catch (DuplicateKeyException e){
            throw new ProductExistsException("Product name already exists!", e);
        }
        if (changed == 0)
            throw new ProductNotFoundException();

    }

    //update product status
    public void updateProductStatus(Integer productId, UpdateProductStatusDto updateDto) {

        int changed = switch (updateDto.getStatus()){
            case ACTIVE -> productRepository.activate(productId);
            case INACTIVE -> productRepository.deactivate(productId);
        };

        if (changed == 0){
            if(!productRepository.existsById(productId))
                throw new ProductNotFoundException();
            throw new ProductHasNoInventoryException();
        }
    }

    //orderable product
    public BigDecimal getUnitPriceForOrder(Integer productId){
        ProductValidation.productIdValidation(productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);
        if (product.getStatus() != ProductStatus.ACTIVE)
            throw new ProductNotAvailableException();
        return product.getCurrentPrice();
    }
}
