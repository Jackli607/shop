package com.nancy.interceptor;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Enumeration;

/**
 * Feign 请求拦截器
 * 将当前请求的请求头（如 X-Reuqest-User）传递到下游服务
 */
@Component
public class FeignRequestInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            Enumeration<String> headerNames = request.getHeaderNames();
            if (headerNames != null) {
                while (headerNames.hasMoreElements()) {
                    String headerName = headerNames.nextElement();
                    String headerValue = request.getHeader(headerName);
                    // 过滤掉不需要传递的请求头
                    if (shouldForward(headerName)) {
                        template.header(headerName, headerValue);
                    }
                }
            }
        }
    }

    private boolean shouldForward(String headerName) {
        // 忽略 Content-Length（Feign 会重新计算）
        return !headerName.equalsIgnoreCase("content-length")
            && !headerName.equalsIgnoreCase("host");
    }
}
