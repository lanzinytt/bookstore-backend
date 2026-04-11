package com.lanzinytt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "账户登录返回数据格式")
public class AccountVO {
    @Schema(description = "主键值")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "角色")
    private Integer role;
    
    @Schema(description = "jwt令牌")
    private String token;
}
