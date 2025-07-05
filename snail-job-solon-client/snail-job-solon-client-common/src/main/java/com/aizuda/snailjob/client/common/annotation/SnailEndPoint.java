package com.aizuda.snailjob.client.common.annotation;




import cn.hutool.core.annotation.AliasFor;
import java.lang.annotation.*;
import org.noear.solon.annotation.Component;

/**
 * @author opensnail
 * @date 2024-04-11 21:34:24
 * @since 3.3.0
 */
@Target({ElementType.METHOD, ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
@Component
public @interface SnailEndPoint {

    /**
     * Alias for {@link Component#value}.
     */
    @AliasFor(annotation = Component.class)
    String value() default "";
}
