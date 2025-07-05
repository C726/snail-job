package com.aizuda.snailjob.common.core.expression.strategy;

import com.aizuda.snailjob.common.core.exception.SnailJobCommonException;
import com.aizuda.snailjob.common.core.util.JsonUtil;


import java.util.Map;
import org.noear.solon.expression.snel.SnEL;

/**
 * Spel表达式解析引擎
 *
 * @author opensnail
 * @date 2023-09-10 12:36:56
 * @since 2.3.0
 */
public class SpELExpressionEngine extends AbstractExpressionEngine {



    // todo  使用 solon-expression 简单高效
    @Override
    protected Object doEval(String expression, Map<String, Object> context) {

        try {
            return SnEL.eval(expression,context);
        } catch (Exception e) {
            throw new SnailJobCommonException("SpEL expression parsing exception. expression:[{}] context:[{}]",
                    expression, JsonUtil.toJsonString(context), e);
        }

    }
}
