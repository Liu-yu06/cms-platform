package com.cms.controller.page;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cms.annotation.RequiresPermission;
import com.cms.common.Constants;
import com.cms.dto.ArticleQueryDTO;
import com.cms.dto.AttachmentQueryDTO;
import com.cms.dto.CommentQueryDTO;
import com.cms.dto.TagQueryDTO;
import com.cms.entity.Category;
import com.cms.entity.Tag;
import com.cms.service.ArticleHistoryService;
import com.cms.service.ArticleService;
import com.cms.service.AttachmentService;
import com.cms.service.CategoryService;
import com.cms.service.CommentService;
import com.cms.service.TagService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 内容管理模块（文章 / 分类 / 标签 / 评论 / 附件）页面控制器。
 * <p>
 * 依赖通过构造器注入，列表页统一向 Model 写入分页对象与回显查询条件。
 *
 * @author cms-team
 */
@Controller
public class ContentPageController {

    private final ArticleService articleService;

    private final CategoryService categoryService;

    private final TagService tagService;

    private final CommentService commentService;

    private final AttachmentService attachmentService;

    private final ArticleHistoryService articleHistoryService;

    public ContentPageController(ArticleService articleService,
                                 CategoryService categoryService,
                                 TagService tagService,
                                 CommentService commentService,
                                 AttachmentService attachmentService,
                                 ArticleHistoryService articleHistoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
        this.tagService = tagService;
        this.commentService = commentService;
        this.attachmentService = attachmentService;
        this.articleHistoryService = articleHistoryService;
    }

    /**
     * 文章分页页。
     */
    @RequiresPermission("content:article:list")
    @GetMapping("/content/articles")
    public String articles(ArticleQueryDTO query, Model model) {
        model.addAttribute("page", articleService.pageArticles(query));
        model.addAttribute("query", query);
        return "content/article";
    }

    /**
     * 分类树页。
     */
    @RequiresPermission("content:category:list")
    @GetMapping("/content/categories")
    public String categories(Model model) {
        model.addAttribute("categoryTree", categoryService.treeCategories());
        return "content/category";
    }

    /**
     * 某个分类下的文章页：强制以该分类为过滤条件（服务端会展开其子分类）。
     */
    @RequiresPermission("content:article:list")
    @GetMapping("/content/categories/{id}/articles")
    public String categoryArticles(@PathVariable("id") Long id, ArticleQueryDTO query, Model model) {
        Category category = categoryService.getById(id);
        query.setCategoryId(id);
        query.setTagId(null);
        return renderScopeArticles(query, "分类", id,
                category == null ? null : category.getCategoryName(),
                "/content/categories", model);
    }

    /**
     * 某个标签下的文章页：强制以该标签为过滤条件。
     */
    @RequiresPermission("content:article:list")
    @GetMapping("/content/tags/{id}/articles")
    public String tagArticles(@PathVariable("id") Long id, ArticleQueryDTO query, Model model) {
        Tag tag = tagService.getById(id);
        query.setTagId(id);
        query.setCategoryId(null);
        return renderScopeArticles(query, "标签", id,
                tag == null ? null : tag.getTagName(),
                "/content/tags", model);
    }

    /**
     * 渲染“某分类 / 某标签下的文章”列表页。
     *
     * @param query     文章查询条件，分类或标签条件已由调用方写入
     * @param scopeType 范围类型名称（分类 / 标签）
     * @param scopeId   范围对象 ID
     * @param scopeName 范围对象名称，为空表示对象已不存在
     * @param backUrl   返回列表页的路径
     * @param model     页面模型
     * @return 视图名
     */
    private String renderScopeArticles(ArticleQueryDTO query, String scopeType, Long scopeId,
                                       String scopeName, String backUrl, Model model) {
        model.addAttribute("scopeType", scopeType);
        model.addAttribute("scopeId", scopeId);
        model.addAttribute("scopeName", scopeName);
        model.addAttribute("backUrl", backUrl);
        if (scopeName == null) {
            return "content/scope-articles";
        }
        model.addAttribute("page", articleService.pageArticles(query));
        model.addAttribute("query", query);
        return "content/scope-articles";
    }

    /**
     * 标签分页页。
     */
    @RequiresPermission("content:tag:list")
    @GetMapping("/content/tags")
    public String tags(TagQueryDTO query, Model model) {
        model.addAttribute("page", tagService.pageTags(query));
        model.addAttribute("query", query);
        return "content/tag";
    }

    /**
     * 评论分页页。
     */
    @RequiresPermission("content:comment:list")
    @GetMapping("/content/comments")
    public String comments(CommentQueryDTO query, Model model) {
        model.addAttribute("page", commentService.pageComments(query));
        model.addAttribute("query", query);
        return "content/comment";
    }

    /**
     * 附件分页页。
     */
    @RequiresPermission("content:attachment:list")
    @GetMapping("/content/attachments")
    public String attachments(AttachmentQueryDTO query, Model model) {
        model.addAttribute("page", attachmentService.pageAttachments(query));
        model.addAttribute("query", query);
        return "content/attachment";
    }

    /**
     * 附件详情页。
     */
    @RequiresPermission("content:attachment:list")
    @GetMapping("/content/attachments/{id}/detail")
    public String attachmentDetail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("attachment", attachmentService.getAttachment(id));
        return "content/attachment-detail";
    }

    /**
     * 撰写文章表单。
     */
    @RequiresPermission("content:article:add")
    @GetMapping("/content/articles/new")
    public String newArticleForm() {
        return "content/article-form";
    }

    /**
     * 编辑文章表单。
     */
    @RequiresPermission("content:article:edit")
    @GetMapping("/content/articles/{id}/edit")
    public String editArticleForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("articleDetail", articleService.viewArticle(id));
        return "content/article-form";
    }

    /**
     * 文章历史版本页。
     */
    @RequiresPermission("content:article:history")
    @GetMapping("/content/articles/{id}/history")
    public String articleHistory(@PathVariable("id") Long id, Model model) {
        model.addAttribute("articleId", id);
        com.cms.entity.Article article = articleService.getById(id);
        model.addAttribute("articleTitle", article == null ? "（文章不存在或已删除）" : article.getTitle());
        model.addAttribute("historyList", articleHistoryService.listHistory(id));
        return "content/article-history";
    }

    /**
     * 文章详情页。
     */
    @RequiresPermission("content:article:list")
    @GetMapping("/content/articles/{id}/detail")
    public String articleDetail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("articleDetail", articleService.viewArticle(id));
        return "content/article-detail";
    }

    /**
     * 新增分类表单。
     * <p>
     * 支持通过 parentId 参数预选父级分类（列表页“新增子分类”入口使用），
     * 同时向页面写入全部一级分类，供下拉选择父级。
     */
    @RequiresPermission("content:category:add")
    @GetMapping("/content/categories/new")
    public String newCategoryForm(@RequestParam(value = "parentId", required = false) Long parentId,
                                  Model model) {
        model.addAttribute("parentOptions", listTopCategories());
        model.addAttribute("preselectParentId",
                parentId == null ? Constants.ROOT_PARENT_ID : parentId);
        return "content/category-form";
    }

    /**
     * 编辑分类表单，回显分类实体。
     */
    @RequiresPermission("content:category:edit")
    @GetMapping("/content/categories/{id}/edit")
    public String editCategoryForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("categoryDetail", categoryService.getById(id));
        model.addAttribute("parentOptions", listTopCategories());
        return "content/category-form";
    }

    /**
     * 查询全部一级分类（parentId=0），按排序号与 ID 升序，作为父级下拉选项。
     *
     * @return 一级分类列表
     */
    private List<Category> listTopCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getParentId, Constants.ROOT_PARENT_ID)
                .orderByAsc(Category::getSortNo)
                .orderByAsc(Category::getId);
        return categoryService.list(wrapper);
    }

    /**
     * 新增标签表单。
     */
    @RequiresPermission("content:tag:add")
    @GetMapping("/content/tags/new")
    public String newTagForm() {
        return "content/tag-form";
    }

    /**
     * 编辑标签表单。
     */
    @RequiresPermission("content:tag:edit")
    @GetMapping("/content/tags/{id}/edit")
    public String editTagForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("tagDetail", tagService.getById(id));
        return "content/tag-form";
    }
}
