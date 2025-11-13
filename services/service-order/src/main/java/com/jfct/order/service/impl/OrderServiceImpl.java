package com.jfct.order.service.impl;
import java.math.BigDecimal;
import java.util.List;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.jfct.order.Order;
import com.jfct.order.feign.ProductFeignClient;
import com.jfct.order.service.OrderService;
import com.jfct.product.Product;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    RestTemplate restTemplate;

    @Autowired
    RestTemplate normalRestTemplate;

    @Autowired
    DiscoveryClient discoveryClient;

    @Autowired
    LoadBalancerClient loadBalancerClient;

    @Autowired
    ProductFeignClient productFeignClient;


    @SentinelResource(value = "createOrder", blockHandler = "createOrderFallback")
    @Override
    public Order createOrder(Long userId, Long productId) {
//        Product product = getProductFromRemoteWithLoadBalanceAnnotation(productId);

        // 改为用Feign来远程调用
        Product product = productFeignClient.getProduct(productId);
        Order order = new Order();
        order.setId(1L);
        // 总金额
        BigDecimal total = product.getPrice().multiply(new BigDecimal(product.getNum()));
        order.setTotalAmount(total);
        order.setUserId(userId);
        order.setNickName("wfql");
        order.setAddress("极峰");
        // 远程查询商品列表
        order.setProductList(List.of(product));
        return order;
    }

    /**
     * 兜底回调
     */
    public Order createOrderFallback(Long userId, Long productId, BlockException ex) {
        Order order = new Order();
        order.setId(0L);
        order.setTotalAmount(new BigDecimal("0"));
        order.setUserId(userId);
        order.setNickName("未知用户");
        order.setAddress("异常信息: " + ex.getClass());
        order.setProductList(null);
        return order;
    }

    private Product getProductFromRemote(Long productId) {
        List<ServiceInstance> instances = discoveryClient.getInstances("service-product");
        ServiceInstance instance = instances.get(0);
        String url = "http://" + instance.getHost() + ":" + instance.getPort() + "/product/" + productId;
        log.info("url:{}", url);
        return normalRestTemplate.getForObject(url, Product.class);
    }

    // 负载均衡
    private Product getProductFromRemoteWithLoadBalance(Long productId) {
//        List<ServiceInstance> instances = discoveryClient.getInstances("service-product");
//        ServiceInstance instance = instances.get(0);
        ServiceInstance instance = loadBalancerClient.choose("service-product");
        String url = "http://" + instance.getHost() + ":" + instance.getPort() + "/product/" + productId;
        log.info("url:{}", url);
        return normalRestTemplate.getForObject(url, Product.class);
    }

    // 负载均衡注解版
    private Product getProductFromRemoteWithLoadBalanceAnnotation(Long productId) {
//        List<ServiceInstance> instances = discoveryClient.getInstances("service-product");
//        ServiceInstance instance = instances.get(0);
//        ServiceInstance instance = loadBalancerClient.choose("service-product");
        String url = "http://service-product/product/" + productId;
        log.info("url:{}", url);
        return restTemplate.getForObject(url, Product.class);
    }
}
