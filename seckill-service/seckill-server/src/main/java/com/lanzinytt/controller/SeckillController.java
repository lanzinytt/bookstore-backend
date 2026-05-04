package com.lanzinytt.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.annotation.AdminOnly;
import com.lanzinytt.constant.RoleConstant;
import com.lanzinytt.dto.SeckillAttemptDTO;
import com.lanzinytt.entity.SeckillActivity;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.SeckillService;
import com.lanzinytt.vo.SeckillAttemptVO;
import com.lanzinytt.vo.SeckillResultVO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/seckill")
@Tag(name = "秒杀接口")
public class SeckillController {

    @Autowired
    private SeckillService seckillService;

    @PostMapping("/activity")
    @Operation(summary = "创建秒杀活动")
    @AdminOnly(RoleConstant.ADMIN)
    public Result<String> createActivity(@RequestBody SeckillActivity activity) {
        seckillService.createActivity(activity);
        return Result.success("创建成功");
    }

    @PostMapping("/activity/update")
    @Operation(summary = "更新秒杀活动")
    @AdminOnly(RoleConstant.ADMIN)
    public Result<String> updateActivity(@RequestBody SeckillActivity activity) {
        seckillService.updateActivity(activity);
        return Result.success("更新成功");
    }

    @DeleteMapping("/activity/{activityId}")
    @Operation(summary = "删除秒杀活动")
    @AdminOnly(RoleConstant.ADMIN)
    public Result<String> deleteActivity(@PathVariable Long activityId) {
        seckillService.deleteActivity(activityId);
        return Result.success("删除成功");
    }

    @GetMapping("/activity/list")
    @Operation(summary = "查询秒杀活动")
    public Result<List<SeckillActivity>> listActivities(@RequestParam(required = false) Integer status) {
        return Result.success(seckillService.listActivities(status));
    }

    @PostMapping("/activity/{activityId}/warmup")
    @Operation(summary = "秒杀令牌预热到Redis")
    @AdminOnly(RoleConstant.ADMIN)
    public Result<String> warmUp(@PathVariable Long activityId) {
        seckillService.warmUpStock(activityId);
        return Result.success("令牌预热成功");
    }

    @PostMapping("/internal/record/{requestId}/success")
    @Operation(summary = "标记秒杀订单成功")
    @AdminOnly(RoleConstant.ADMIN)
    public Result<Void> markSuccess(@PathVariable String requestId, @RequestParam Long orderId) {
        seckillService.markOrderSuccess(requestId, orderId);
        return Result.success();
    }

    @PostMapping("/internal/record/{requestId}/failed")
    @Operation(summary = "标记秒杀订单失败")
    @AdminOnly(RoleConstant.ADMIN)
    public Result<Void> markFailed(@PathVariable String requestId,
            @RequestParam Long activityId,
            @RequestParam Long customerId,
            @RequestParam String failReason) {
        seckillService.markOrderFailed(requestId, activityId, customerId, failReason);
        return Result.success();
    }

    @PostMapping("/attempt")
    @Operation(summary = "秒杀抢购")
    public Result<SeckillAttemptVO> attempt(@RequestBody SeckillAttemptDTO dto) {
        return Result.success(seckillService.attempt(dto.getActivityId(), dto.getCustomerId()));
    }

    @GetMapping("/result/{requestId}")
    @Operation(summary = "查询秒杀结果")
    public Result<SeckillResultVO> result(@PathVariable String requestId) {
        return Result.success(seckillService.queryResult(requestId));
    }
}
