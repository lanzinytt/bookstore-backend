package com.lanzinytt.dto;

import java.time.Duration;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户申请邀请码收到数据")
public class ShareCodeDTO {
    @Schema(description = "邀请过期时长")
    private Duration timetolive;
}
