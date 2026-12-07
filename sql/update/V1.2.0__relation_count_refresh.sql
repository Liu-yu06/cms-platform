-- ----------------------------------------------------------------------------
-- 版本：V1.2.0
-- 说明：分类 / 标签关联文章页与附件真实上传下载
--   1. 重算 cms_category.article_count 与 cms_tag.article_count，
--      消除历史数据中冗余统计与实际文章数不一致的问题；
--   2. 该脚本不含表结构变更，可重复执行。
-- 统计口径：
--   cms_category.article_count 仅保存直属文章数，父分类的文章数在组装分类树时逐级累加；
--   cms_tag.article_count 保存标签被未删除关联记录引用的次数。
-- 执行方式：mysql --default-character-set=utf8mb4 -u<用户> -p <数据库名> < 本文件
-- ----------------------------------------------------------------------------

UPDATE cms_category c
SET article_count = (SELECT COUNT(1) FROM cms_article a WHERE a.category_id = c.id AND a.deleted = 0)
WHERE c.deleted = 0;

UPDATE cms_tag t
SET article_count = (SELECT COUNT(1) FROM cms_article_tag at2 WHERE at2.tag_id = t.id AND at2.deleted = 0)
WHERE t.deleted = 0;
