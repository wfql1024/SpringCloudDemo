package com.jfct.product.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/test")
    public String test() {
        return "test no slash";
    }

    @GetMapping("/test/")
    public String testSlash() {
        return "test with slash";
    }
}
