package com.ocrv.helper.quartz.internal.collision;

import com.ocrv.helper.quartz.api.CollisionStrategy;
import lombok.experimental.UtilityClass;

@UtilityClass
public class CollisionStrategies {

    public static final CollisionStrategy FAIL =
            new FailCollisionStrategy();

    public static final CollisionStrategy SKIP =
            new SkipCollisionStrategy();

    public static final CollisionStrategy REPLACE =
            new ReplaceCollisionStrategy();

}