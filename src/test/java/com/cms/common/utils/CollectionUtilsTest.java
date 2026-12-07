package com.cms.common.utils;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 集合工具测试。
 *
 * @author cms-team
 */
public class CollectionUtilsTest {

    @Test
    public void testIsEmpty() {
        Assert.assertTrue(CollectionUtils.isEmpty((List<?>) null));
        Assert.assertTrue(CollectionUtils.isEmpty(CollectionUtils.newArrayList()));
        Assert.assertFalse(CollectionUtils.isEmpty(Arrays.asList(1)));
    }

    @Test
    public void testSafeList() {
        Assert.assertEquals(0, CollectionUtils.safeList(null).size());
        Assert.assertEquals(1, CollectionUtils.safeList(Arrays.asList(1)).size());
    }

    @Test
    public void testPartition() {
        List<Integer> source = Arrays.asList(1, 2, 3, 4, 5);
        List<List<Integer>> parts = CollectionUtils.partition(source, 2);
        Assert.assertEquals(3, parts.size());
        Assert.assertEquals(2, parts.get(0).size());
        Assert.assertEquals(1, parts.get(2).size());
    }

    @Test
    public void testPartitionInvalidBatch() {
        Assert.assertTrue(CollectionUtils.partition(Arrays.asList(1), 0).isEmpty());
        Assert.assertTrue(CollectionUtils.partition(null, 2).isEmpty());
    }

    @Test
    public void testRemoveDuplicates() {
        List<Integer> result = CollectionUtils.removeDuplicates(
                Arrays.asList(1, 2, 2, 3, 1));
        Assert.assertEquals(Arrays.asList(1, 2, 3), result);
    }

    @Test
    public void testMerge() {
        List<Integer> merged = CollectionUtils.merge(
                Arrays.asList(1, 2), null, Arrays.asList(3));
        Assert.assertEquals(Arrays.asList(1, 2, 3), merged);
    }

    @Test
    public void testFirst() {
        Assert.assertEquals(Integer.valueOf(1), CollectionUtils.first(Arrays.asList(1, 2)));
        Assert.assertNull(CollectionUtils.first(null));
    }

    @Test
    public void testSize() {
        Assert.assertEquals(0, CollectionUtils.size(null));
        Assert.assertEquals(2, CollectionUtils.size(Arrays.asList(1, 2)));
    }

    @Test
    public void testAsList() {
        List<String> list = CollectionUtils.asList("a", "b");
        Assert.assertEquals(2, list.size());
    }

    @Test
    public void testIsNotEmpty() {
        Assert.assertTrue(CollectionUtils.isNotEmpty(Arrays.asList(1)));
        Assert.assertFalse(CollectionUtils.isNotEmpty(null));
    }

    @Test
    public void testIsEmptyMap() {
        Assert.assertTrue(CollectionUtils.isEmpty((java.util.Map<?, ?>) null));
        Assert.assertTrue(CollectionUtils.isEmpty(new java.util.HashMap<>()));
    }

    @Test
    public void testNewHashSet() {
        Assert.assertEquals(0, CollectionUtils.newHashSet().size());
    }

    @Test
    public void testRemoveDuplicatesEmpty() {
        Assert.assertTrue(CollectionUtils.removeDuplicates(null).isEmpty());
    }

    @Test
    public void testFirstEmptyListReturnsNull() {
        Assert.assertNull(CollectionUtils.first(new ArrayList<>()));
    }

    @Test
    public void testPartitionExactMultiple() {
        List<List<Integer>> parts = CollectionUtils.partition(
                Arrays.asList(1, 2, 3, 4), 2);
        Assert.assertEquals(2, parts.size());
        Assert.assertEquals(2, parts.get(1).size());
    }

    @Test
    public void testMergeAllNull() {
        Assert.assertTrue(CollectionUtils.merge(null, null).isEmpty());
    }
}
