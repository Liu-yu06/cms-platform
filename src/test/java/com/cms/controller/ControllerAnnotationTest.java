package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RequiresPermission;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Method;

/**
 * 控制器路径与权限注解存在性测试。
 * <p>
 * 不启动 Spring 容器，仅通过反射核对 CONTRACT 8.11~8.14 要求的
 * 路径、权限标识与写操作 @Log 注解是否齐备。
 *
 * @author cms-customer-domain
 */
public class ControllerAnnotationTest {

    @Test
    public void testCustomerBasePath() {
        RequestMapping mapping = CustomerController.class.getAnnotation(RequestMapping.class);
        Assert.assertNotNull(mapping);
        Assert.assertEquals("/api/customers", mapping.value()[0]);
    }

    @Test
    public void testCustomerCreatePermissionAndLog() throws NoSuchMethodException {
        Method method = CustomerController.class.getMethod("create",
                com.cms.dto.CustomerCreateDTO.class);
        RequiresPermission permission = method.getAnnotation(RequiresPermission.class);
        Assert.assertNotNull(permission);
        Assert.assertEquals("customer:customer:add", permission.value()[0]);
        Assert.assertNotNull(method.getAnnotation(Log.class));
        Assert.assertNotNull(method.getAnnotation(PostMapping.class));
    }

    @Test
    public void testCustomerDeletePermission() throws NoSuchMethodException {
        Method method = CustomerController.class.getMethod("delete", Long.class);
        RequiresPermission permission = method.getAnnotation(RequiresPermission.class);
        Assert.assertNotNull(permission);
        Assert.assertEquals("customer:customer:delete", permission.value()[0]);
        Assert.assertNotNull(method.getAnnotation(DeleteMapping.class));
    }

    @Test
    public void testCustomerAssignPermission() throws NoSuchMethodException {
        Method method = CustomerController.class.getMethod("assignOwner",
                Long.class, com.cms.dto.CustomerAssignOwnerDTO.class);
        RequiresPermission permission = method.getAnnotation(RequiresPermission.class);
        Assert.assertNotNull(permission);
        Assert.assertEquals("customer:customer:assign", permission.value()[0]);
        PostMapping mapping = method.getAnnotation(PostMapping.class);
        Assert.assertNotNull(mapping);
        Assert.assertEquals("/{id}/owner", mapping.value()[0]);
    }

    @Test
    public void testCustomerStatusLevelPaths() throws NoSuchMethodException {
        Method status = CustomerController.class.getMethod("changeStatus",
                Long.class, com.cms.dto.CustomerStatusUpdateDTO.class);
        PutMapping statusMapping = status.getAnnotation(PutMapping.class);
        Assert.assertEquals("/{id}/status", statusMapping.value()[0]);
        Method level = CustomerController.class.getMethod("changeLevel",
                Long.class, com.cms.dto.CustomerLevelUpdateDTO.class);
        PutMapping levelMapping = level.getAnnotation(PutMapping.class);
        Assert.assertEquals("/{id}/level", levelMapping.value()[0]);
    }

    @Test
    public void testContactRecordBasePath() {
        RequestMapping mapping = ContactRecordController.class.getAnnotation(RequestMapping.class);
        Assert.assertNotNull(mapping);
        Assert.assertEquals("/api/contact-records", mapping.value()[0]);
    }

    @Test
    public void testContactRecordAddPermission() throws NoSuchMethodException {
        Method method = ContactRecordController.class.getMethod("create",
                com.cms.dto.ContactRecordCreateDTO.class);
        RequiresPermission permission = method.getAnnotation(RequiresPermission.class);
        Assert.assertNotNull(permission);
        Assert.assertEquals("customer:record:add", permission.value()[0]);
        Assert.assertNotNull(method.getAnnotation(Log.class));
    }

    @Test
    public void testOperationLogBasePath() {
        RequestMapping mapping = OperationLogController.class.getAnnotation(RequestMapping.class);
        Assert.assertNotNull(mapping);
        Assert.assertEquals("/api/operation-logs", mapping.value()[0]);
    }

    @Test
    public void testOperationLogCleanMapping() throws NoSuchMethodException {
        Method method = OperationLogController.class.getMethod("clean");
        DeleteMapping mapping = method.getAnnotation(DeleteMapping.class);
        Assert.assertNotNull(mapping);
        Assert.assertEquals("/clean", mapping.value()[0]);
        RequiresPermission permission = method.getAnnotation(RequiresPermission.class);
        Assert.assertNotNull(permission);
        Assert.assertEquals("monitor:operlog:delete", permission.value()[0]);
    }

    @Test
    public void testDashboardBasePathAndPermission() {
        RequestMapping mapping = DashboardController.class.getAnnotation(RequestMapping.class);
        Assert.assertNotNull(mapping);
        Assert.assertEquals("/api/dashboard", mapping.value()[0]);
        RequiresPermission permission = DashboardController.class.getAnnotation(RequiresPermission.class);
        Assert.assertNotNull(permission);
        Assert.assertEquals("monitor:dashboard:list", permission.value()[0]);
    }

    @Test
    public void testDashboardSummaryMapping() throws NoSuchMethodException {
        Method method = DashboardController.class.getMethod("summary");
        GetMapping mapping = method.getAnnotation(GetMapping.class);
        Assert.assertNotNull(mapping);
        Assert.assertEquals("/summary", mapping.value()[0]);
    }

    @Test
    public void testDashboardTrendMapping() throws NoSuchMethodException {
        Method method = DashboardController.class.getMethod("trend", Integer.class);
        GetMapping mapping = method.getAnnotation(GetMapping.class);
        Assert.assertNotNull(mapping);
        Assert.assertEquals("/trend", mapping.value()[0]);
    }
}
