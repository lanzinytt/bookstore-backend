package com.lanzinytt.service;

import java.util.List;

import com.lanzinytt.entity.SeckillActivity;
import com.lanzinytt.vo.SeckillAttemptVO;
import com.lanzinytt.vo.SeckillResultVO;

public interface SeckillService {

    void createActivity(SeckillActivity activity);

    void updateActivity(SeckillActivity activity);

    void deleteActivity(Long activityId);

    List<SeckillActivity> listActivities(Integer status);

    void warmUpStock(Long activityId);

    SeckillAttemptVO attempt(Long activityId, Long customerId);

    void markOrderSuccess(String requestId, Long orderId);

    void markOrderFailed(String requestId, Long activityId, Long customerId, String failReason);

    SeckillResultVO queryResult(String requestId);
}
