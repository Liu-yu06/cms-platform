package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RepeatSubmit;
import com.cms.annotation.RequiresPermission;
import com.cms.common.PageResult;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.CustomerAssignOwnerDTO;
import com.cms.dto.CustomerBatchDTO;
import com.cms.dto.CustomerCreateDTO;
import com.cms.dto.CustomerLevelUpdateDTO;
import com.cms.dto.CustomerQueryDTO;
import com.cms.dto.CustomerStatusUpdateDTO;
import com.cms.dto.CustomerUpdateDTO;
import com.cms.service.CustomerService;
import com.cms.vo.CustomerDetailVO;
import com.cms.vo.CustomerOptionVO;
import com.cms.vo.CustomerStatsVO;
import com.cms.vo.CustomerVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 客户管理控制器。
 * <p>
 * 路径与权限标识严格遵循 CONTRACT 8.11：
 * 列表 / 详情 / 新增 / 编辑 / 删除 / 批量删除 / 分配负责人 /
 * 状态流转 / 等级调整 / 下拉选项 / 统计。
 *
 * @author cms-customer-domain
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    /**
     * 客户多条件分页。
     */
    @GetMapping
    @RequiresPermission("customer:customer:list")
    public Result<PageResult<CustomerVO>> list(CustomerQueryDTO query) {
        return Result.success(customerService.pageCustomers(query));
    }

    /**
     * 客户详情。
     */
    @GetMapping("/{id}")
    @RequiresPermission("customer:customer:list")
    public Result<CustomerDetailVO> detail(@PathVariable("id") Long id) {
        return Result.success(customerService.getCustomerDetail(id));
    }

    /**
     * 新增客户。
     */
    @PostMapping
    @RequiresPermission("customer:customer:add")
    @Log(title = "客户管理", businessType = LogBusinessTypeEnum.INSERT)
    @RepeatSubmit(interval = 5000L)
    public Result<Long> create(@Valid @RequestBody CustomerCreateDTO dto) {
        return Result.success("客户创建成功", customerService.createCustomer(dto));
    }

    /**
     * 编辑客户。
     */
    @PutMapping
    @RequiresPermission("customer:customer:edit")
    @Log(title = "客户管理", businessType = LogBusinessTypeEnum.UPDATE)
    public Result<Void> update(@Valid @RequestBody CustomerUpdateDTO dto) {
        customerService.updateCustomer(dto);
        return Result.success();
    }

    /**
     * 删除客户。
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("customer:customer:delete")
    @Log(title = "客户管理", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Void> delete(@PathVariable("id") Long id) {
        customerService.deleteCustomer(id);
        return Result.success();
    }

    /**
     * 批量删除客户。
     */
    @DeleteMapping("/batch")
    @RequiresPermission("customer:customer:delete")
    @Log(title = "客户管理", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Integer> batchDelete(@Valid @RequestBody CustomerBatchDTO dto) {
        return Result.success("批量删除成功", customerService.batchDeleteCustomers(dto));
    }

    /**
     * 分配负责人。
     */
    @PostMapping("/{id}/owner")
    @RequiresPermission("customer:customer:assign")
    @Log(title = "客户管理", businessType = LogBusinessTypeEnum.GRANT)
    public Result<Void> assignOwner(@PathVariable("id") Long id,
                                   @Valid @RequestBody CustomerAssignOwnerDTO dto) {
        customerService.assignOwner(id, dto);
        return Result.success();
    }

    /**
     * 客户状态流转。
     */
    @PutMapping("/{id}/status")
    @RequiresPermission("customer:customer:edit")
    @Log(title = "客户管理", businessType = LogBusinessTypeEnum.UPDATE)
    public Result<Void> changeStatus(@PathVariable("id") Long id,
                                    @Valid @RequestBody CustomerStatusUpdateDTO dto) {
        customerService.changeStatus(id, dto);
        return Result.success();
    }

    /**
     * 客户等级调整。
     */
    @PutMapping("/{id}/level")
    @RequiresPermission("customer:customer:edit")
    @Log(title = "客户管理", businessType = LogBusinessTypeEnum.UPDATE)
    public Result<Void> changeLevel(@PathVariable("id") Long id,
                                   @Valid @RequestBody CustomerLevelUpdateDTO dto) {
        customerService.changeLevel(id, dto);
        return Result.success();
    }

    /**
     * 客户下拉选项。
     */
    @GetMapping("/options")
    @RequiresPermission("customer:customer:list")
    public Result<List<CustomerOptionVO>> options() {
        return Result.success(customerService.listOptions());
    }

    /**
     * 客户统计卡片。
     */
    @GetMapping("/statistics")
    @RequiresPermission("customer:customer:list")
    public Result<CustomerStatsVO> statistics() {
        return Result.success(customerService.getStats());
    }
}
