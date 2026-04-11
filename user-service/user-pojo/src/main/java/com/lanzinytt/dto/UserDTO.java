package com.lanzinytt.dto;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户登录或注册时传递数据")
public class UserDTO implements Serializable{
    
    @Schema(description = "用户名")
    private String username;
    
    @Schema(description = "密码")
    private String password;

    @Schema(description = "邀请码")
    private String code;
}
