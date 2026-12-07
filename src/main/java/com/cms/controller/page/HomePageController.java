package com.cms.controller.page;

import com.cms.annotation.RequiresPermission;
import com.cms.common.SecurityUtils;
import com.cms.common.SessionUser;
import com.cms.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 首页与仪表盘页面控制器。
 * <p>
 * 采用服务端渲染：返回 JSP 逻辑视图名，依赖通过构造器注入，
 * 与字段注入相比更利于保证依赖不可变与单元测试。
 *
 * @author cms-team
 */
@Controller
public class HomePageController {

    /**
     * 登录后内容区的默认页面候选，按模块顺序取第一个当前用户有权访问的页面。
     */
    private static final String[][] DEFAULT_PAGES = {
            {"monitor:dashboard:list", "/dashboard"},
            {"content:article:list", "/content/articles"},
            {"content:comment:list", "/content/comments"},
            {"customer:customer:list", "/customer/customers"},
            {"customer:record:list", "/customer/records"},
            {"monitor:operlog:list", "/monitor/operation-logs"},
            {"monitor:loginlog:list", "/monitor/login-logs"},
            {"system:user:list", "/system/users"},
            {"system:role:list", "/system/roles"},
            {"system:permission:list", "/system/permissions"}
    };

    /**
     * 所有候选页面均无权限时使用的兜底页面。
     */
    private static final String FALLBACK_PAGE = "/profile";

    private final DashboardService dashboardService;

    /**
     * 构造器注入（推荐）：单一构造器，Spring 自动装配。
     */
    public HomePageController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * 登录页（未登录可访问，已在拦截器放行）。
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * 主框架页，携带当前登录用户用于顶栏展示。
     */
    @GetMapping("/home")
    public String home(Model model) {
        SessionUser currentUser = SecurityUtils.getLoginUser();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("defaultPage", resolveDefaultPage());
        return "main";
    }

    /**
     * 仪表盘，注入汇总数据与状态分布。
     */
    @RequiresPermission("monitor:dashboard:list")
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("summary", dashboardService.summary());
        model.addAttribute("articleStatus", dashboardService.articleStatusDistribution());
        model.addAttribute("customerLevel", dashboardService.customerLevelDistribution());
        return "dashboard";
    }

    /**
     * 根路径统一进入登录页。
     * <p>
     * DispatcherServlet 映射 "/" 会接管目录请求，欢迎页无法触发，
     * 因此显式映射根路径重定向到登录页，避免出现 noHandlerFound 404。
     */
    /**
     * 解析内容区的默认页面：按模块顺序返回第一个当前用户有权访问的页面，
     * 避免登录后首屏落在无权限的页面上。
     */
    private String resolveDefaultPage() {
        for (String[] candidate : DEFAULT_PAGES) {
            if (SecurityUtils.hasPermission(candidate[0])) {
                return candidate[1];
            }
        }
        return FALLBACK_PAGE;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }

    /**
     * 根路径统一进入主框架。
     */
    @GetMapping("/view-root")
    public String rootEntry() {
        return "redirect:/home";
    }

    /**
     * 个人中心页。
     */
    @GetMapping("/profile")
    public String profile() {
        return "profile";
    }
}
