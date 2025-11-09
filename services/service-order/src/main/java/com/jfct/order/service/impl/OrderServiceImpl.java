package com.jfct.order.service.impl;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import com.jfct.order.Order;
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

    @Override
    public Order createOrder(Long userId, Long productId) {
        Product product = getProductFromRemoteWithLoadBalanceAnnotation(productId);
        Order order = new Order();
        order.setId(1L);
        // 总金额
        BigDecimal total = product.getPrice().multiply(new BigDecimal(product.getNum()));
        order.setTotalAmount(total);
        order.setUserId(userId);
        order.setNickName("wfql");
        order.setAddress("极峰");
        // 远程查询商品列表
        order.setProductList(Arrays.asList(product));
        return order;
    }

    private Product getProductFromRemote(Long productId) {
        List<ServiceInstance> instances = discoveryClient.getInstances("service-product");
        ServiceInstance instance = instances.get(0);
        String url = "http://" + instance.getHost() + ":" + instance.getPort() + "/product/" + productId;
        log.info("url:{}", url);
        Product product = normalRestTemplate.getForObject(url, Product.class);


        return product;
    }

    // 负载均衡
    private Product getProductFromRemoteWithLoadBalance(Long productId) {
//        List<ServiceInstance> instances = discoveryClient.getInstances("service-product");
//        ServiceInstance instance = instances.get(0);
        ServiceInstance instance = loadBalancerClient.choose("service-product");
        String url = "http://" + instance.getHost() + ":" + instance.getPort() + "/product/" + productId;
        log.info("url:{}", url);
        Product product = normalRestTemplate.getForObject(url, Product.class);
        return product;
    }

    // 负载均衡注解版
    private Product getProductFromRemoteWithLoadBalanceAnnotation(Long productId) {
//        List<ServiceInstance> instances = discoveryClient.getInstances("service-product");
//        ServiceInstance instance = instances.get(0);
//        ServiceInstance instance = loadBalancerClient.choose("service-product");
        String url = "http://service-product/product/" + productId;
        log.info("url:{}", url);
        Product product = restTemplate.getForObject(url, Product.class);
        return product;
    }
}
