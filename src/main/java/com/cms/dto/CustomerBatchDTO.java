package com.cms.dto;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * 客户批量操作入参。
 * <p>
 * 用于批量删除、批量分配等场景，ID 列表非空且单次数量受上限保护，
 * 防止前端误传超大集合造成全表误操作。
 *
 * @author cms-customer-domain
 */
public class CustomerBatchDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 客户 ID 列表，必填，至少 1 个，最多 100 个 */
    @NotEmpty(message = "批量操作的客户 ID 列表不能为空")
    @Size(max = 100, message = "单次批量操作最多支持 100 个客户")
    private List<Long> ids;

    public List<Long> getIds() {
        return ids;
    }

    public void setIds(List<Long> ids) {
        this.ids = ids;
    }
}
