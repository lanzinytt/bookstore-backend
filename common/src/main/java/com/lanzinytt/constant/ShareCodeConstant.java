package com.lanzinytt.constant;

import java.time.Duration;

public class ShareCodeConstant {
    public static final String CHAR_POOL="ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    public static final Integer POOL_LENTH=32;
    public static final Integer CODE_LENTH=12;
    public static final Integer MAX_GEN_TIMES=10;
    public static final Duration DEFAULT_TTL = Duration.ofHours(24);
}
