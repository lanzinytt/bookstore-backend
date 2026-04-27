package com.lanzinytt.constant;

/**
 * 秒杀相关状态常量（跨模块/跨服务共享）
 */
public final class SeckillStatusConstant {

    private SeckillStatusConstant() {
    }

    /**
     * SeckillAttemptVO / SeckillResultVO 的字符串状态
     */
    public static final class AttemptStatus {
        private AttemptStatus() {
        }

        public static final String QUEUEING = "QUEUEING";
        public static final String SUCCESS = "SUCCESS";
        public static final String FAILED = "FAILED";
    }

    /**
     * seckill_order_record 表：秒杀请求记录状态
     */
    public static final class OrderRecordStatus {
        private OrderRecordStatus() {
        }

        public static final int QUEUEING = 0;
        public static final int SUCCESS = 1;
        public static final int FAILED = 2;
    }

    /**
     * seckill_activity 表：活动状态
     */
    public static final class ActivityStatus {
        private ActivityStatus() {
        }

        public static final int NOT_STARTED = 0;
        public static final int RUNNING = 1;
        public static final int ENDED = 2;
    }
}
