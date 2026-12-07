package com.cms.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.cms.common.UserContext;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * MyBatis-Plus 审计字段自动填充处理器。
 * <p>
 * 插入时自动写入 create_time / update_time / create_by / update_by，
 * 更新时自动刷新 update_time / update_by，无需业务代码手工维护。
 *
 * @author cms-team
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 新增数据时的填充策略。
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        Date now = new Date();
        Long currentUserId = UserContext.getUserId();
        String currentUsername = UserContext.getUsername();

        this.strictInsertFill(metaObject, "createTime", Date.class, now);
        this.strictInsertFill(metaObject, "updateTime", Date.class, now);
        if (currentUserId != null) {
            this.strictInsertFill(metaObject, "createBy", Long.class, currentUserId);
            this.strictInsertFill(metaObject, "updateBy", Long.class, currentUserId);
        } else {
            // 未登录场景（如注册）写入系统占位账号
            this.strictInsertFill(metaObject, "createBy", Long.class, 0L);
            this.strictInsertFill(metaObject, "updateBy", Long.class, 0L);
        }
        // 用户名兜底，便于无上下文场景排查
        if (currentUsername == null) {
            currentUsername = "system";
        }
    }

    /**
     * 更新数据时的填充策略。
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        Long currentUserId = UserContext.getUserId();
        this.strictUpdateFill(metaObject, "updateTime", Date.class, new Date());
        // 未登录或无上下文场景（如登录过程回写登录信息）写入系统占位账号，
        // 避免 update_by 列 NOT NULL 约束导致更新失败。
        Long operatorId = currentUserId != null ? currentUserId : 0L;
        this.strictUpdateFill(metaObject, "updateBy", Long.class, operatorId);
    }
}
