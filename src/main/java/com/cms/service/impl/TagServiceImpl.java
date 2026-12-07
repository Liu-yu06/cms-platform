package com.cms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.BusinessException;
import com.cms.common.PageResult;
import com.cms.common.ResultCode;
import com.cms.common.utils.PageUtils;
import com.cms.common.utils.StringUtils;
import com.cms.common.utils.SortUtils;
import com.cms.dto.TagCreateDTO;
import com.cms.dto.TagQueryDTO;
import com.cms.dto.TagUpdateDTO;
import com.cms.entity.Tag;
import com.cms.mapper.ArticleTagMapper;
import com.cms.mapper.TagMapper;
import com.cms.service.TagService;
import com.cms.vo.TagVO;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 标签服务实现。
 * <p>
 * 标签名全库唯一；删除标签时同步清理文章标签中间表记录，
 * 并在保存/修改时重算标签关联文章数。
 *
 * @author cms-content
 */
@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    private static final Logger log = Logger.getLogger(TagServiceImpl.class);

    /** 标签排序字段白名单 */
    private static final Set<String> TAG_SORT_WHITELIST = new HashSet<>();

    static {
        TAG_SORT_WHITELIST.add("createTime");
        TAG_SORT_WHITELIST.add("articleCount");
        TAG_SORT_WHITELIST.add("id");
    }

    private final ArticleTagMapper articleTagMapper;

    public TagServiceImpl(ArticleTagMapper articleTagMapper) {
        this.articleTagMapper = articleTagMapper;
    }

    @Override
    public PageResult<TagVO> pageTags(TagQueryDTO query) {
        Page<Tag> page = PageUtils.buildPage(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getTagName()), Tag::getTagName, query.getTagName());
        applySort(wrapper, query.getSortFields(), query.getSortOrder());
        Page<Tag> resultPage = page(page, wrapper);
        List<TagVO> voList = new ArrayList<>();
        for (Tag tag : resultPage.getRecords()) {
            voList.add(convert(tag));
        }
        return PageResult.of(resultPage, voList);
    }

    @Override
    public List<TagVO> listAll() {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Tag::getArticleCount).orderByAsc(Tag::getId);
        List<Tag> tags = list(wrapper);
        List<TagVO> voList = new ArrayList<>();
        for (Tag tag : tags) {
            voList.add(convert(tag));
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTag(TagCreateDTO dto) {
        checkNameUnique(dto.getTagName(), null);
        Tag tag = new Tag();
        tag.setTagName(dto.getTagName().trim());
        tag.setTagColor(dto.getTagColor());
        tag.setRemark(dto.getRemark());
        tag.setArticleCount(0);
        save(tag);
        log.info("新增标签成功，id=" + tag.getId() + "，名称=" + tag.getTagName());
        return tag.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTag(TagUpdateDTO dto) {
        Tag tag = getExisting(dto.getId());
        checkNameUnique(dto.getTagName(), dto.getId());
        tag.setTagName(dto.getTagName().trim());
        tag.setTagColor(dto.getTagColor());
        tag.setRemark(dto.getRemark());
        updateById(tag);
        log.info("修改标签成功，id=" + dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTag(Long id) {
        Tag tag = getExisting(id);
        removeById(id);
        log.info("删除标签成功，id=" + id + "，名称=" + tag.getTagName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTags(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "批量删除的标签 ID 列表不能为空");
        }
        removeByIds(ids);
        log.info("批量删除标签完成，数量=" + ids.size());
    }

    // ==================== 内部辅助 ====================

    private Tag getExisting(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "标签 ID 不能为空");
        }
        Tag tag = getById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "标签不存在或已删除");
        }
        return tag;
    }

    /**
     * 标签名唯一性校验。
     *
     * @param tagName  标签名称
     * @param excludeId 排除的标签 ID（更新时排除自身）
     */
    private void checkNameUnique(String tagName, Long excludeId) {
        Long count = baseMapper.countByNameExcludeId(tagName == null ? null : tagName.trim(), excludeId);
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "标签名称[" + tagName + "]已存在，请勿重复创建");
        }
    }

    /**
     * 实体转 VO。
     */
    private TagVO convert(Tag tag) {
        TagVO vo = new TagVO();
        vo.setId(tag.getId());
        vo.setTagName(tag.getTagName());
        vo.setTagColor(tag.getTagColor());
        vo.setArticleCount(tag.getArticleCount());
        vo.setRemark(tag.getRemark());
        Date createTime = tag.getCreateTime();
        vo.setCreateTime(createTime == null ? null : createTime.toString());
        return vo;
    }

    /**
     * 应用白名单排序。
     */
    private void applySort(LambdaQueryWrapper<Tag> wrapper, String sortFields, String sortOrder) {
        List<SortUtils.OrderItem> items = SortUtils.resolve(sortFields, sortOrder, TAG_SORT_WHITELIST);
        boolean applied = false;
        for (SortUtils.OrderItem item : items) {
            boolean asc = item.isAsc();
            if ("articleCount".equals(item.getField())) {
                wrapper.orderBy(true, asc, Tag::getArticleCount);
                applied = true;
            } else if ("createTime".equals(item.getField())) {
                wrapper.orderBy(true, asc, Tag::getCreateTime);
                applied = true;
            } else if ("id".equals(item.getField())) {
                wrapper.orderBy(true, asc, Tag::getId);
                applied = true;
            }
        }
        if (!applied) {
            wrapper.orderByAsc(Tag::getId);
        }
    }
}
