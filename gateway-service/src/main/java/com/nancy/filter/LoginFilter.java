package com.nancy.filter;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.nancy.constant.CodeMsgConstant;
import com.nancy.util.JwtUtil;
import com.nancy.util.Result;
import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component // 交个spring容器了
@Order(-1)  // 执行顺序，数字越小，优先级越高
public class LoginFilter implements GlobalFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        AntPathMatcher antPathMatcher = new AntPathMatcher();

        String[] arr = {"/login/**","/file/**","/pay/**","/seller/upload","/seller/sellerRegister"};

        // 1. 获取请求路径，判断是否是登陆请求。
        ServerHttpRequest request = exchange.getRequest();
        String uri = request.getURI().getPath(); // /login/adminLogin

        // 循环  判断是否是登陆操作
        for (String s : arr) {
            if(antPathMatcher.match(s, uri)){
                return chain.filter(exchange);
            }
        }

        // 不是登陆登陆请求， 获取请求头的token，解析。
        String jwtToken = request.getHeaders().getFirst("token");
        if(StringUtils.isEmpty(jwtToken)){
            // token无效
            return getVoidMono(exchange);
        }
        ServerHttpRequest newRequest = null;
        try {
            // 解析成功，token没有过期，之前 登陆过。直接放行。
            Claims claims = JwtUtil.parseJwt(jwtToken);
            String currentUserId = claims.getId();
            String subject = claims.getSubject();

            // 构造用户信息 JSON（适配 JwtRealm 的 LoginInfo 格式）
            JSONObject userJson = new JSONObject();
            userJson.put("userId", currentUserId);
            // 从 subject 中提取 username
            try {
                JSONObject subObj = JSONObject.parseObject(subject);
                userJson.put("username", subObj.get("username"));
                // 如果有 sellerId 等字段也放进去
                if (subObj.containsKey("sellerId")) {
                    userJson.put("role", "business");
                } else if (subObj.containsKey("sourceType")) {
                    userJson.put("role", "user");
                } else {
                    userJson.put("role", "platform");
                }
            } catch (Exception e) {
                userJson.put("username", currentUserId);
                userJson.put("role", "business");
            }

            newRequest = request.mutate()
                    .header("X-Reuqest-User", userJson.toJSONString())
                    .header("X-Request-Source", "gateway-service")
                    .build();
        } catch (Exception e) {
            // 解析不成功。token无效，反馈token无效信息
            System.err.println("Token解析失败: " + e.getMessage());
            e.printStackTrace();
            return getVoidMono(exchange);
        }
        // 放行
        return chain.filter(exchange.mutate().request(newRequest).build());

    }

    private Mono<Void> getVoidMono(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        //设置响应码,我要自己处理
        response.setStatusCode(HttpStatus.OK);
        //设置响应头编码
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        //设置响应内容
        Result result = Result.fail(CodeMsgConstant.JWTTOKEN_INVALID);
        //不输出为null的字段
        byte[] bytes = JSONObject.toJSONBytes(result, SerializerFeature.WriteMapNullValue);
        DataBuffer wrap = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(wrap));
    }
}
