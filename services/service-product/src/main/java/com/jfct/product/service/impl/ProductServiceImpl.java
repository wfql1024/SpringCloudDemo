package com.jfct.product.service.impl;
import java.math.BigDecimal;

import com.jfct.product.Product;
import com.jfct.product.service.ProductService;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl implements ProductService {

    @Override
    public Product getProductById(Long productId) {
        Product product = new Product();
        product.setId(1L);
        product.setPrice(new BigDecimal("120"));
        product.setProductName("Apple - " + productId);
        product.setNum(2);


        return product;
    }
}
