package com.nancy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginParamDto {
    /*
    * JSR3非空校验，直接打上@NotNull注解即可在controller层判断是否为空，无序手动比对
    * */
    private String username;
    private String password;
}
