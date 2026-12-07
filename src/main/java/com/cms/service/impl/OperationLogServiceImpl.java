package com.cms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.BusinessException;
import com.cms.common.PageResult;
import com.cms.common.ResultCode;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.common.utils.PageUtils;
import com.cms.dto.OperationLogQueryDTO;
import com.cms.entity.OperationLog;
import com.cms.mapper.OperationLogMapper;
import com.cms.service.OperationLogService;
import com.cms.vo.OperationLogVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 操作日志服务实现。
 * <p>
 * 展示侧对请求参数 JSON 中出现的手机号模式做脱敏；
 * 删除与清空均走 MyBatis-Plus 逻辑删除，不物理删数据。
 *
 * @author cms-customer-domain
 */
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog>
        implements OperationLogService {

    /** 11 位大陆手机号模式 */
    private static final Pattern PHONE_PATTERN = Pattern.compile("1[3-9]\\d{9}");

    /** 邮箱地址模式（请求参数 JSON 中可能携带） */
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    @Override
    public PageResult<OperationLogVO> pageLogs(OperationLogQueryDTO query) {
        Page<OperationLogVO> page = buildPage(query);
        baseMapper.selectLogPage(page, query);
        List<OperationLogVO> records = page.getRecords();
        for (OperationLogVO vo : records) {
            LogBusinessTypeEnum typeEnum = LogBusinessTypeEnum.fromCode(vo.getBusinessType());
            vo.setBusinessTypeName(typeEnum == null ? null : typeEnum.getLabel());
            vo.setStatusName(vo.getStatus() != null && vo.getStatus() == 0 ? "正常" : "异常");
            vo.setRequestParam(maskPhoneInText(vo.getRequestParam()));
        }
        return PageResult.of(page, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteLog(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "日志 ID 不能为空");
        }
        OperationLog log = getById(id);
        if (log == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "日志不存在或已删除");
        }
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchDeleteLogs(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "批量删除的日志 ID 列表不能为空");
        }
        boolean ok = removeByIds(ids);
        return ok ? ids.size() : 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cleanAllLogs() {
        // 逻辑删除全部：MP 逻辑删除插件会把 delete 改写为 update set deleted=1
        long total = count();
        remove(new QueryWrapper<OperationLog>());
        return (int) total;
    }

    @Override
    public Page<OperationLogVO> buildPage(OperationLogQueryDTO query) {
        return PageUtils.buildPage(query == null ? null : query.getPageNum(),
                query == null ? null : query.getPageSize());
    }

    /**
     * 对任意文本中的手机号与邮箱片段做脱敏。
     * 请求参数是 JSON 字符串，不做结构解析，直接正则替换，
     * 保留参数结构的同时避免明文敏感信息外泄。
     */
    static String maskPhoneInText(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        // 先脱敏手机号
        Matcher phoneMatcher = PHONE_PATTERN.matcher(text);
        StringBuffer buffer = new StringBuffer();
        while (phoneMatcher.find()) {
            String phone = phoneMatcher.group();
            String masked = phone.substring(0, 3) + "****" + phone.substring(7);
            phoneMatcher.appendReplacement(buffer, masked);
        }
        phoneMatcher.appendTail(buffer);
        // 再脱敏邮箱：用户名仅保留首字符
        Matcher emailMatcher = EMAIL_PATTERN.matcher(buffer.toString());
        StringBuffer emailBuffer = new StringBuffer();
        while (emailMatcher.find()) {
            String email = emailMatcher.group();
            int atIndex = email.indexOf('@');
            String masked = email.charAt(0) + "****" + email.substring(atIndex);
            emailMatcher.appendReplacement(emailBuffer, masked);
        }
        emailMatcher.appendTail(emailBuffer);
        return emailBuffer.toString();
    }
}
