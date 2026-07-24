package com.tokenseckill.utils;

import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.util.Map;

/**
 * SpEL 表达式解析工具
 * 用于解析注解中的动态 key 表达式
 */
public class ElParser {

    private static final SpelExpressionParser PARSER = new SpelExpressionParser();

    /**
     * 解析 SpEL 表达式
     *
     * @param elString 表达式字符串，如 "#id" 或 "#user.id" 或 "'list'"
     * @param params   方法参数映射
     * @return 解析后的值
     */
    public static String parse(String elString, Map<String, Object> params) {
        // 创建表达式解析上下文
        StandardEvaluationContext context = new StandardEvaluationContext();

        // 设置参数变量
        if (params != null) {
            params.forEach(context::setVariable);
        }

        // 解析表达式
        Expression expression = PARSER.parseExpression(elString);

        // 获取值并转为字符串
        Object value = expression.getValue(context);
        return value != null ? value.toString() : null;
    }
}

