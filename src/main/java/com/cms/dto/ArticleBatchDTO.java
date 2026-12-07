package com.cms.dto;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * 文章批量操作入参。
 * <p>
 * 批量发布仅允许待审核/已下架状态的文章；
 * 批量下架仅允许已发布状态的文章。
 *
 * @author cms-content
 */
public class ArticleBatchDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 待批量处理的文章 ID 列表 */
    @NotEmpty(message = "批量操作的文章 ID 列表不能为空")
    private List<Long> ids;

    public List<Long> getIds() {
        return ids;
    }

    public void setIds(List<Long> ids) {
        this.ids = ids;
    }
}
