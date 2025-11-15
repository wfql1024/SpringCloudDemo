package com.jfct.gateway.predicate;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import org.springframework.cloud.gateway.handler.predicate.AbstractRoutePredicateFactory;
import org.springframework.cloud.gateway.handler.predicate.GatewayPredicate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ServerWebExchange;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

@Component
public class VipRoutePredicateFactory extends AbstractRoutePredicateFactory<VipRoutePredicateFactory.Config> {
    public static final String PARAM_KEY = "param";
    public static final String VALUE_KEY = "value";

    public VipRoutePredicateFactory() {
        super(VipRoutePredicateFactory.Config.class);
    }

    public List<String> shortcutFieldOrder() {
        return Arrays.asList("param", "value");
    }

    public Predicate<ServerWebExchange> apply(final VipRoutePredicateFactory.Config config) {
        return new GatewayPredicate() {
            public boolean test(ServerWebExchange exchange) {
                System.out.println("config.value = " + config.getValue());
                System.out.println("config.param = " + config.getParam());
                // 如果值不指定, 那么只要判断有没有指定的参数键
                if (!StringUtils.hasText(config.value)) {
                    return exchange.getRequest().getQueryParams().containsKey(config.param);
                } else {
                    // 地址栏可以传入多个同名参数, 在底层会进行合并, 返回该参数的值的列表, 因此可以转成列表
                    List<String> values = (List)exchange.getRequest().getQueryParams().get(config.param);
                    System.out.println("valuesFromParam = " + values);
                    if (values == null) {
                        return false;
                    } else {
                        for(String value : values) {
                            if (value != null && value.equals(config.value)) {
                                return true;
                            }
                        }

                        return false;
                    }
                }
            }

            public Object getConfig() {
                return config;
            }

            public String toString() {
                return String.format("Query: param=%s value=%s", config.getParam(), config.getValue());
            }
        };
    }

    @Getter
    @Validated
    public static class Config {
        private @NotEmpty String param;
        private String value;

        public VipRoutePredicateFactory.Config setParam(String param) {
            this.param = param;
            return this;
        }

        public VipRoutePredicateFactory.Config setValue(String value) {
            this.value = value;
            return this;
        }
    }
}
