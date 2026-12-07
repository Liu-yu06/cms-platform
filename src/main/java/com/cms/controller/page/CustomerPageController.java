package com.cms.controller.page;

import com.cms.annotation.RequiresPermission;
import com.cms.dto.ContactRecordQueryDTO;
import com.cms.dto.CustomerQueryDTO;
import com.cms.service.ContactRecordService;
import com.cms.service.CustomerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 客户关系模块（客户档案 / 跟进记录）页面控制器。
 * <p>
 * 依赖以 final 声明并经构造器注入，客户页同时携带统计数据，
 * 跟进记录页支持按客户维度过滤。
 *
 * @author cms-team
 */
@Controller
public class CustomerPageController {

    private final CustomerService customerService;

    private final ContactRecordService contactRecordService;

    public CustomerPageController(CustomerService customerService,
                                  ContactRecordService contactRecordService) {
        this.customerService = customerService;
        this.contactRecordService = contactRecordService;
    }

    /**
     * 客户分页页，附带客户漏斗统计。
     */
    @RequiresPermission("customer:customer:list")
    @GetMapping("/customer/customers")
    public String customers(CustomerQueryDTO query, Model model) {
        model.addAttribute("page", customerService.pageCustomers(query));
        model.addAttribute("stats", customerService.getStats());
        model.addAttribute("query", query);
        return "customer/customer";
    }

    /**
     * 跟进记录分页页。
     */
    @RequiresPermission("customer:record:list")
    @GetMapping("/customer/records")
    public String records(ContactRecordQueryDTO query, Model model) {
        model.addAttribute("page", contactRecordService.pageRecords(query));
        model.addAttribute("query", query);
        return "customer/record";
    }

    /**
     * 新增客户表单。
     */
    @RequiresPermission("customer:customer:add")
    @GetMapping("/customer/customers/new")
    public String newCustomerForm() {
        return "customer/customer-form";
    }

    /**
     * 编辑客户表单。
     */
    @RequiresPermission("customer:customer:edit")
    @GetMapping("/customer/customers/{id}/edit")
    public String editCustomerForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("customerDetail", customerService.getCustomerDetail(id));
        return "customer/customer-form";
    }

    /**
     * 客户详情页。
     */
    @RequiresPermission("customer:customer:list")
    @GetMapping("/customer/customers/{id}/detail")
    public String customerDetail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("customerDetail", customerService.getCustomerDetail(id));
        return "customer/customer-detail";
    }

    /**
     * 新增跟进记录表单，可携带客户 ID。
     */
    @RequiresPermission("customer:record:add")
    @GetMapping("/customer/records/new")
    public String newRecordForm() {
        return "customer/record-form";
    }

    /**
     * 跟进记录详情页。
     */
    @RequiresPermission("customer:record:list")
    @GetMapping("/customer/records/{id}/detail")
    public String recordDetail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("recordDetail", contactRecordService.getRecordDetail(id));
        return "customer/record-detail";
    }
}
