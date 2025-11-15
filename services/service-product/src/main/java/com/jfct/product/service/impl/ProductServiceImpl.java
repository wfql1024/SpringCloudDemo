package com.jfct.product.service.impl;
import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

import com.jfct.product.Product;
import com.jfct.product.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

    @Override
    public Product getProductById(Long productId) {
        System.out.println("被远程调用...");
        Product product = new Product();
        product.setId(1L);
        product.setPrice(new BigDecimal("120"));
        product.setProductName("Apple - " + productId);
        product.setNum(2);

//        // 服务阻塞测试超时与重试
//        try {
//            TimeUnit.SECONDS.sleep(100);
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }

        return product;
    }
}
