package com.lanzinytt.entity;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户数据")
public class User {
    @Schema(description = "序列化ID")
    private static final long serialVersionUID=1L; //TODO 序列化
    
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "昵称（实际登录时传入）")
    private String username;

    @Schema(description = "用户真实姓名")
    private String name;

    @Schema(description = "密码")
    private String password;

    @Schema(description = "用户账号启用状态")
    private Integer status;

    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
