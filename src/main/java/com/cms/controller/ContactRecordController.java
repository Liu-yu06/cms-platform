package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RepeatSubmit;
import com.cms.annotation.RequiresPermission;
import com.cms.common.PageResult;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.ContactRecordCreateDTO;
import com.cms.dto.ContactRecordQueryDTO;
import com.cms.dto.CustomerBatchDTO;
import com.cms.service.ContactRecordService;
import com.cms.vo.ContactRecordDetailVO;
import com.cms.vo.ContactRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 客户跟进记录控制器。
 * <p>
 * 路径与权限标识遵循 CONTRACT 8.12。
 *
 * @author cms-customer-domain
 */
@RestController
@RequestMapping("/api/contact-records")
public class ContactRecordController {

    @Autowired
    private ContactRecordService contactRecordService;

    /**
     * 跟进记录分页。
     */
    @GetMapping
    @RequiresPermission("customer:record:list")
    public Result<PageResult<ContactRecordVO>> list(ContactRecordQueryDTO query) {
        return Result.success(contactRecordService.pageRecords(query));
    }

    /**
     * 跟进记录详情。
     */
    @GetMapping("/{id}")
    @RequiresPermission("customer:record:list")
    public Result<ContactRecordDetailVO> detail(@PathVariable("id") Long id) {
        return Result.success(contactRecordService.getRecordDetail(id));
    }

    /**
     * 新增跟进记录（回写客户下次联系时间）。
     */
    @PostMapping
    @RequiresPermission("customer:record:add")
    @Log(title = "跟进记录", businessType = LogBusinessTypeEnum.INSERT)
    @RepeatSubmit(interval = 5000L)
    public Result<Long> create(@Valid @RequestBody ContactRecordCreateDTO dto) {
        return Result.success("跟进记录已保存", contactRecordService.createRecord(dto));
    }

    /**
     * 删除跟进记录。
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("customer:record:delete")
    @Log(title = "跟进记录", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Void> delete(@PathVariable("id") Long id) {
        contactRecordService.deleteRecord(id);
        return Result.success();
    }

    /**
     * 批量删除跟进记录。
     */
    @DeleteMapping("/batch")
    @RequiresPermission("customer:record:delete")
    @Log(title = "跟进记录", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Integer> batchDelete(@Valid @RequestBody CustomerBatchDTO dto) {
        return Result.success("批量删除成功", contactRecordService.batchDeleteRecords(dto));
    }
}
