package com.cms.service.impl;

import com.cms.common.BusinessException;
import com.cms.common.ResultCode;
import com.cms.common.enums.CustomerLevelEnum;
import com.cms.common.enums.CustomerSourceEnum;
import com.cms.common.enums.CustomerStatusEnum;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 客户状态机与取值规则。
 * <p>
 * 把客户生命周期流转规则从服务实现中抽出，形成可独立测试的纯规则类：
 * <ul>
 *   <li>前向边：潜在(1) -> 意向(2) -> 成交(3)；</li>
 *   <li>任意状态均可标记流失(4)；</li>
 *   <li>流失客户不允许回流，成交客户不允许回退。</li>
 * </ul>
 * 等级与来源取值合法性同样在此统一校验。
 *
 * @author cms-customer-domain
 */
final class CustomerFlowRule {

    /** 合法前向边表：from -> 允许的 to 集合 */
    private static final Map<Integer, Set<Integer>> FORWARD_EDGES = new HashMap<>();

    static {
        // 潜在客户只能向前推进到意向
        FORWARD_EDGES.put(CustomerStatusEnum.POTENTIAL.getCode(),
                Collections.singleton(CustomerStatusEnum.INTENTION.getCode()));
        // 意向客户只能向前推进到成交
        FORWARD_EDGES.put(CustomerStatusEnum.INTENTION.getCode(),
                Collections.singleton(CustomerStatusEnum.DEAL.getCode()));
        // 成交客户阶段无合法前向
        FORWARD_EDGES.put(CustomerStatusEnum.DEAL.getCode(), Collections.<Integer>emptySet());
        // 流失客户冻结，不允许回流
        FORWARD_EDGES.put(CustomerStatusEnum.LOST.getCode(), Collections.<Integer>emptySet());
    }

    private CustomerFlowRule() {
    }

    /**
     * 判断状态流转是否合法。
     *
     * @param from 原状态码
     * @param to   目标状态码
     * @return 合法返回 true
     */
    static boolean canTransition(Integer from, Integer to) {
        if (from == null || to == null) {
            return false;
        }
        // 任意状态可标记流失
        if (to == CustomerStatusEnum.LOST.getCode()) {
            return true;
        }
        Set<Integer> allowed = FORWARD_EDGES.get(from);
        return allowed != null && allowed.contains(to);
    }

    /**
     * 状态码转中文名。
     */
    static String describeStatus(Integer code) {
        CustomerStatusEnum statusEnum = CustomerStatusEnum.fromCode(code);
        return statusEnum == null ? String.valueOf(code) : statusEnum.getLabel();
    }

    /**
     * 校验客户等级，非法抛业务异常。
     */
    static void validateLevel(Integer level) {
        if (level != null && !CustomerLevelEnum.isValidCode(level)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "客户等级取值非法：" + level);
        }
    }

    /**
     * 校验客户来源，非法抛业务异常。
     */
    static void validateSource(Integer source) {
        if (source != null && !CustomerSourceEnum.isValidCode(source)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "客户来源取值非法：" + source);
        }
    }
}
