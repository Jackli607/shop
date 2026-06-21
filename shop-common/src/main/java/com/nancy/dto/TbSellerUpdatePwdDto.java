package com.nancy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TbSellerUpdatePwdDto {
    private String rePass;
    private String pass;
    private String newPass;
}
