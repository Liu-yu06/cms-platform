package com.cms.mapper;

import org.junit.Assert;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.HashSet;
import java.util.Set;

/**
 * Mapper XML 与接口一致性静态测试。
 * <p>
 * 读取 resources/mapper 下本域 6 个 XML，校验 namespace 与接口全限定名一致，
 * 且 XML 中声明的语句 id 均能在对应接口中找到同名方法，
 * 防止 MyBatis 启动时才暴露的绑定错误。
 *
 * @author cms-auth
 */
public class MapperXmlConsistencyTest {

    private static final String MAPPER_DIR =
            "src/main/resources/mapper";

    private Document parse(String fileName) throws Exception {
        File file = new File(MAPPER_DIR, fileName);
        Assert.assertTrue("XML 文件应存在：" + fileName, file.exists());
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setValidating(false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(file);
    }

    private Set<String> collectStatementIds(Document doc) {
        Set<String> ids = new HashSet<>();
        String[] tags = {"select", "insert", "update", "delete"};
        for (String tag : tags) {
            NodeList nodes = doc.getElementsByTagName(tag);
            for (int i = 0; i < nodes.getLength(); i++) {
                Node item = nodes.item(i);
                Node idAttr = item.getAttributes().getNamedItem("id");
                if (idAttr != null) {
                    ids.add(idAttr.getNodeValue());
                }
            }
        }
        return ids;
    }

    private void checkNamespace(Document doc, String expectedNamespace) {
        Node ns = doc.getDocumentElement().getAttributes().getNamedItem("namespace");
        Assert.assertNotNull("mapper 节点必须声明 namespace", ns);
        Assert.assertEquals(expectedNamespace, ns.getNodeValue());
    }

    private void checkIdsExistOnInterface(String interfaceName, Set<String> ids) throws Exception {
        Class<?> clazz = Class.forName(interfaceName);
        for (String id : ids) {
            boolean found = false;
            for (java.lang.reflect.Method method : clazz.getDeclaredMethods()) {
                if (method.getName().equals(id)) {
                    found = true;
                    break;
                }
            }
            Assert.assertTrue("接口 " + interfaceName + " 缺少 XML 语句对应的方法：" + id, found);
        }
    }

    @Test
    public void testSysUserMapperXml() throws Exception {
        Document doc = parse("SysUserMapper.xml");
        checkNamespace(doc, "com.cms.mapper.SysUserMapper");
        Set<String> ids = collectStatementIds(doc);
        Assert.assertTrue(ids.contains("selectByUsername"));
        Assert.assertTrue(ids.contains("selectRoleCodesByUserId"));
        Assert.assertTrue(ids.contains("selectPermissionCodesByUserId"));
        checkIdsExistOnInterface("com.cms.mapper.SysUserMapper", ids);
    }

    @Test
    public void testSysRoleMapperXml() throws Exception {
        Document doc = parse("SysRoleMapper.xml");
        checkNamespace(doc, "com.cms.mapper.SysRoleMapper");
        Set<String> ids = collectStatementIds(doc);
        Assert.assertTrue(ids.contains("selectRolesByUserId"));
        checkIdsExistOnInterface("com.cms.mapper.SysRoleMapper", ids);
    }

    @Test
    public void testSysPermissionMapperXml() throws Exception {
        Document doc = parse("SysPermissionMapper.xml");
        checkNamespace(doc, "com.cms.mapper.SysPermissionMapper");
        Set<String> ids = collectStatementIds(doc);
        Assert.assertTrue(ids.contains("selectAllMenuList"));
        Assert.assertTrue(ids.contains("selectMenuListByUserId"));
        checkIdsExistOnInterface("com.cms.mapper.SysPermissionMapper", ids);
    }

    @Test
    public void testSysUserRoleMapperXml() throws Exception {
        Document doc = parse("SysUserRoleMapper.xml");
        checkNamespace(doc, "com.cms.mapper.SysUserRoleMapper");
        Set<String> ids = collectStatementIds(doc);
        Assert.assertTrue(ids.contains("selectRoleIdsByUserId"));
        Assert.assertTrue(ids.contains("deleteByUserId"));
        checkIdsExistOnInterface("com.cms.mapper.SysUserRoleMapper", ids);
    }

    @Test
    public void testSysRolePermissionMapperXml() throws Exception {
        Document doc = parse("SysRolePermissionMapper.xml");
        checkNamespace(doc, "com.cms.mapper.SysRolePermissionMapper");
        Set<String> ids = collectStatementIds(doc);
        Assert.assertTrue(ids.contains("selectPermissionIdsByRoleId"));
        checkIdsExistOnInterface("com.cms.mapper.SysRolePermissionMapper", ids);
    }

    @Test
    public void testSysLoginLogMapperXml() throws Exception {
        Document doc = parse("SysLoginLogMapper.xml");
        checkNamespace(doc, "com.cms.mapper.SysLoginLogMapper");
        Set<String> ids = collectStatementIds(doc);
        Assert.assertTrue(ids.contains("selectLoginLogPage"));
        Assert.assertTrue(ids.contains("physicallyClearAll"));
        checkIdsExistOnInterface("com.cms.mapper.SysLoginLogMapper", ids);
    }

    @Test
    public void testAllXmlUseNoDollarSubstitution() throws Exception {
        // 防止 XML 中出现 ${} 拼接用户输入，只允许 #{}
        String[] files = {
                "SysUserMapper.xml", "SysRoleMapper.xml", "SysPermissionMapper.xml",
                "SysUserRoleMapper.xml", "SysRolePermissionMapper.xml", "SysLoginLogMapper.xml"
        };
        for (String file : files) {
            String content = new String(
                    java.nio.file.Files.readAllBytes(new File(MAPPER_DIR, file).toPath()),
                    "UTF-8");
            Assert.assertFalse(file + " 不应包含 ${} 拼接", content.contains("${"));
        }
    }
}
