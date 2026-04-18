package com.lanzinytt.dto;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户（客户）注册时传递数据")
public class CustomerRegisterDTO implements Serializable{
    
    @Schema(description = "用户名/邮箱")
    private String username;
    
    @Schema(description = "密码")
    private String password;

    @Schema(description = "客户姓名")
    private String name;

    @Schema(description = "电话")
    private String phone;

    @Schema(description = "地址")
    private String address;
}
