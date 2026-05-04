package com.lanzinytt.service.Impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lanzinytt.constant.SeckillMQConstant;
import com.lanzinytt.constant.SeckillStatusConstant;
import com.lanzinytt.entity.SeckillActivity;
import com.lanzinytt.entity.SeckillOrderRecord;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.SeckillActivityMapper;
import com.lanzinytt.mapper.SeckillOrderRecordMapper;
import com.lanzinytt.mq.SeckillOrderMessage;
import com.lanzinytt.service.SeckillService;
import com.lanzinytt.vo.SeckillAttemptVO;
import com.lanzinytt.vo.SeckillResultVO;

@Service
public class SeckillServiceImpl implements SeckillService {

    private static final String TOKEN_PREFIX = "token:";
    private static final Long LUA_NOT_READY = -1L;
    private static final Long LUA_DUPLICATE = -2L;

    private static final DefaultRedisScript<Long> TAKE_TOKEN_SCRIPT = new DefaultRedisScript<>("""
            if redis.call('EXISTS', KEYS[1]) == 0 then
                return -1
            end
            if redis.call('EXISTS', KEYS[2]) == 1 then
                return -2
            end
            local token = redis.call('RPOP', KEYS[1])
            if not token then
                return 0
            end
            redis.call('SET', KEYS[2], token)
            return 1
            """, Long.class);

    @Autowired
    private SeckillActivityMapper seckillActivityMapper;

    @Autowired
    private SeckillOrderRecordMapper seckillOrderRecordMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private void validateActivity(SeckillActivity activity) {
        if (activity == null || activity.getBookId() == null || activity.getTotalStock() == null) {
            throw new BaseException("活动参数不完整");
        }
        if (activity.getStartTime() == null || activity.getEndTime() == null) {
            throw new BaseException("活动时间不能为空");
        }
        if (!activity.getEndTime().isAfter(activity.getStartTime())) {
            throw new BaseException("活动结束时间必须晚于开始时间");
        }
    }

    @Override
    public void createActivity(SeckillActivity activity) {
        validateActivity(activity);
        activity.setId(null);
        activity.setStatus(SeckillStatusConstant.ActivityStatus.NOT_STARTED);
        activity.setCreateTime(LocalDateTime.now());
        activity.setUpdateTime(LocalDateTime.now());
        if (seckillActivityMapper.insert(activity) <= 0) {
            throw new BaseException("创建秒杀活动失败");
        }
    }

    @Override
    public void updateActivity(SeckillActivity activity) {
        if (activity == null || activity.getId() == null) {
            throw new BaseException("活动ID不能为空");
        }
        validateActivity(activity);

        SeckillActivity existing = seckillActivityMapper.selectById(activity.getId());
        if (existing == null) {
            throw new BaseException("秒杀活动不存在");
        }

        activity.setCreateTime(existing.getCreateTime());
        activity.setUpdateTime(LocalDateTime.now());
        if (activity.getStatus() == null) {
            activity.setStatus(existing.getStatus());
        }

        if (seckillActivityMapper.updateById(activity) <= 0) {
            throw new BaseException("更新秒杀活动失败");
        }
    }

    @Override
    public void deleteActivity(Long activityId) {
        if (activityId == null) {
            throw new BaseException("活动ID不能为空");
        }

        SeckillActivity activity = seckillActivityMapper.selectById(activityId);
        if (activity == null) {
            throw new BaseException("秒杀活动不存在");
        }

        stringRedisTemplate.delete(tokenKey(activityId));
        if (seckillActivityMapper.deleteById(activityId) <= 0) {
            throw new BaseException("删除秒杀活动失败");
        }
    }

    @Override
    public List<SeckillActivity> listActivities(Integer status) {
        LambdaQueryWrapper<SeckillActivity> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(SeckillActivity::getStatus, status);
        }
        wrapper.orderByDesc(SeckillActivity::getId);
        return seckillActivityMapper.selectList(wrapper);
    }

    @Override
    public void warmUpStock(Long activityId) {
        SeckillActivity activity = seckillActivityMapper.selectById(activityId);
        if (activity == null) {
            throw new BaseException("秒杀活动不存在");
        }
        String tokenKey = tokenKey(activityId);
        stringRedisTemplate.delete(tokenKey);
        for (int i = 0; i < activity.getTotalStock(); i++) {
            stringRedisTemplate.opsForList().leftPush(tokenKey, TOKEN_PREFIX + activityId + ":" + i);
        }
        long ttlSeconds = Math.max(60, java.time.Duration.between(LocalDateTime.now(), activity.getEndTime()).getSeconds() + 86400);
        stringRedisTemplate.expire(tokenKey, ttlSeconds, TimeUnit.SECONDS);
    }

    @Override
    public SeckillAttemptVO attempt(Long activityId, Long customerId) {
        if (activityId == null || customerId == null) {
            throw new BaseException("活动ID和客户ID不能为空");
        }

        SeckillActivity activity = seckillActivityMapper.selectById(activityId);
        if (activity == null) {
            throw new BaseException("秒杀活动不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getStartTime()) || now.isAfter(activity.getEndTime())) {
            throw new BaseException("不在秒杀时间窗口内");
        }

        String userMarkKey = userBoughtKey(activityId, customerId);
        Boolean hasBought = stringRedisTemplate.hasKey(userMarkKey);
        if (Boolean.TRUE.equals(hasBought)) {
            throw new BaseException("请勿重复抢购");
        }

        Long takeResult = stringRedisTemplate.execute(TAKE_TOKEN_SCRIPT, List.of(tokenKey(activityId), userMarkKey));
        if (Objects.equals(takeResult, LUA_NOT_READY)) {
            throw new BaseException("秒杀令牌不存在，请先预热库存");
        }
        if (Objects.equals(takeResult, LUA_DUPLICATE)) {
            throw new BaseException("请勿重复抢购");
        }
        if (!Objects.equals(takeResult, 1L)) {
            throw new BaseException("库存不足");
        }

        long buyerTtlSeconds = Math.max(60, java.time.Duration.between(LocalDateTime.now(), activity.getEndTime()).getSeconds() + 86400);
        stringRedisTemplate.expire(userMarkKey, buyerTtlSeconds, TimeUnit.SECONDS);

        String requestId = UUID.randomUUID().toString().replace("-", "");
        SeckillOrderRecord record = SeckillOrderRecord.builder()
                .requestId(requestId)
                .activityId(activityId)
                .customerId(customerId)
                .bookId(activity.getBookId())
            .status(SeckillStatusConstant.OrderRecordStatus.QUEUEING)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        try {
            seckillOrderRecordMapper.insert(record);
        } catch (DuplicateKeyException e) {
            returnToken(activityId, customerId);
            throw new BaseException("请勿重复抢购");
        } catch (RuntimeException e) {
            returnToken(activityId, customerId);
            throw e;
        }

        SeckillOrderMessage message = SeckillOrderMessage.builder()
                .requestId(requestId)
                .activityId(activityId)
                .customerId(customerId)
                .bookId(activity.getBookId())
                .seckillPrice(activity.getSeckillPrice())
                .requestTime(LocalDateTime.now())
                .build();
        rabbitTemplate.convertAndSend(
                SeckillMQConstant.EXCHANGE,
                SeckillMQConstant.ORDER_CREATE_ROUTING_KEY,
                message);

        return SeckillAttemptVO.builder()
                .requestId(requestId)
            .status(SeckillStatusConstant.AttemptStatus.QUEUEING)
                .message("排队中")
                .build();
    }

    private void returnToken(Long activityId, Long customerId) {
        if (activityId == null || customerId == null) {
            throw new BaseException("活动ID和客户ID不能为空");
        }
        String buyerKey = userBoughtKey(activityId, customerId);
        String token = stringRedisTemplate.opsForValue().get(buyerKey);
        if (token == null || token.isBlank()) {
            return;
        }
        stringRedisTemplate.delete(buyerKey);
        stringRedisTemplate.opsForList().leftPush(tokenKey(activityId), token);
    }

    @Override
    public void markOrderSuccess(String requestId, Long orderId) {
        if (requestId == null || requestId.isBlank() || orderId == null) {
            throw new BaseException("秒杀成功回写参数不完整");
        }
        LambdaQueryWrapper<SeckillOrderRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SeckillOrderRecord::getRequestId, requestId);
        SeckillOrderRecord record = seckillOrderRecordMapper.selectOne(wrapper);
        if (record == null) {
            throw new BaseException("秒杀记录不存在");
        }
        record.setStatus(SeckillStatusConstant.OrderRecordStatus.SUCCESS);
        record.setOrderId(orderId);
        record.setFailReason(null);
        record.setUpdateTime(LocalDateTime.now());
        seckillOrderRecordMapper.updateById(record);
    }

    @Override
    public void markOrderFailed(String requestId, Long activityId, Long customerId, String failReason) {
        if (requestId == null || requestId.isBlank()) {
            throw new BaseException("requestId不能为空");
        }
        returnToken(activityId, customerId);

        LambdaQueryWrapper<SeckillOrderRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SeckillOrderRecord::getRequestId, requestId);
        SeckillOrderRecord record = seckillOrderRecordMapper.selectOne(wrapper);
        if (record == null) {
            return;
        }
        record.setStatus(SeckillStatusConstant.OrderRecordStatus.FAILED);
        record.setFailReason(failReason == null || failReason.isBlank() ? "秒杀订单创建失败" : failReason);
        record.setUpdateTime(LocalDateTime.now());
        seckillOrderRecordMapper.updateById(record);
    }

    @Override
    public SeckillResultVO queryResult(String requestId) {
        if (requestId == null || requestId.isBlank()) {
            throw new BaseException("requestId不能为空");
        }

        String redisResultKey = resultKey(requestId);
        String redisResult = stringRedisTemplate.opsForValue().get(redisResultKey);
        if (redisResult != null) {
            if (redisResult.startsWith("SUCCESS:")) {
                Long orderId = Long.parseLong(redisResult.substring("SUCCESS:".length()));
                return SeckillResultVO.builder()
                        .requestId(requestId)
                        .status("SUCCESS")
                        .orderId(orderId)
                        .build();
            }
            return SeckillResultVO.builder()
                    .requestId(requestId)
                    .status("FAILED")
                    .failReason(redisResult)
                    .build();
        }

        LambdaQueryWrapper<SeckillOrderRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SeckillOrderRecord::getRequestId, requestId);
        SeckillOrderRecord record = seckillOrderRecordMapper.selectOne(wrapper);
        if (record == null) {
            throw new BaseException("秒杀记录不存在");
        }

        if (Objects.equals(record.getStatus(), SeckillStatusConstant.OrderRecordStatus.QUEUEING)) {
            return SeckillResultVO.builder()
                    .requestId(requestId)
                .status(SeckillStatusConstant.AttemptStatus.QUEUEING)
                    .build();
        }
        if (Objects.equals(record.getStatus(), SeckillStatusConstant.OrderRecordStatus.SUCCESS)) {
            return SeckillResultVO.builder()
                    .requestId(requestId)
                .status(SeckillStatusConstant.AttemptStatus.SUCCESS)
                    .orderId(record.getOrderId())
                    .build();
        }
        return SeckillResultVO.builder()
                .requestId(requestId)
            .status(SeckillStatusConstant.AttemptStatus.FAILED)
                .failReason(record.getFailReason())
                .build();
    }

    private String tokenKey(Long activityId) {
        return "seckill:tokens:" + activityId;
    }

    private String userBoughtKey(Long activityId, Long customerId) {
        return "seckill:buyer:" + activityId + ":" + customerId;
    }

    private String resultKey(String requestId) {
        return "seckill:result:" + requestId;
    }
}
