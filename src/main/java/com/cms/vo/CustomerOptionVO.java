package com.cms.vo;

import java.io.Serializable;

/**
 * 客户下拉选项视图对象。
 * <p>
 * 用于跟进记录、报表筛选等场景的客户选择器，
 * 只携带选择所需的最小字段集合。
 *
 * @author cms-customer-domain
 */
public class CustomerOptionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 客户主键 */
    private Long id;

    /** 客户名称 */
    private String customerName;

    /** 客户编号 */
    private String customerCode;

    /** 当前状态中文名 */
    private String statusName;

    public CustomerOptionVO() {
    }

    public CustomerOptionVO(Long id, String customerName, String customerCode, String statusName) {
        this.id = id;
        this.customerName = customerName;
        this.customerCode = customerCode;
        this.statusName = statusName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }
}
