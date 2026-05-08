package com.anti.fraud.modules.knowledge.service;

import com.anti.fraud.modules.knowledge.entity.KnowledgeNode;
import com.anti.fraud.modules.knowledge.entity.KnowledgeEdge;
import com.anti.fraud.modules.knowledge.mapper.KnowledgeNodeMapper;
import com.anti.fraud.modules.knowledge.mapper.KnowledgeEdgeMapper;
import com.anti.fraud.modules.knowledge.service.impl.KnowledgeServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 知识图谱服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("知识图谱服务测试")
class KnowledgeServiceTest {

    @Mock
    private KnowledgeNodeMapper knowledgeNodeMapper;

    @Mock
    private KnowledgeEdgeMapper knowledgeEdgeMapper;

    @InjectMocks
    private KnowledgeServiceImpl knowledgeService;

    private KnowledgeNode testNode;
    private KnowledgeEdge testEdge;

    @BeforeEach
    void setUp() {
        testNode = new KnowledgeNode();
        testNode.setId(1L);
        testNode.setNodeId("node-uuid-001");
        testNode.setName("电信诈骗识别");
        testNode.setType(1);
        testNode.setContent("电信诈骗防范知识");
        testNode.setHotness(100);
        testNode.setStatus(1);
        testNode.setDeleted(0);
        testNode.setCreateTime(LocalDateTime.now());
        testNode.setUpdateTime(LocalDateTime.now());

        testEdge = new KnowledgeEdge();
        testEdge.setId(1L);
        testEdge.setEdgeId("edge-uuid-001");
        testEdge.setSourceNodeId("node-uuid-001");
        testEdge.setTargetNodeId("node-uuid-002");
        testEdge.setEdgeType(1);
        testEdge.setWeight(1.0);
        testEdge.setStatus(1);
        testEdge.setDeleted(0);
    }

    @Test
    @DisplayName("创建知识节点成功")
    void createNode_Success() {
        // Given
        when(knowledgeNodeMapper.insert(any(KnowledgeNode.class))).thenReturn(1);

        KnowledgeNode newNode = new KnowledgeNode();
        newNode.setName("新知识节点");
        newNode.setType(1);
        newNode.setContent("新知识内容");

        // When
        String nodeId = knowledgeService.createNode(newNode);

        // Then
        assertNotNull(nodeId);
        assertNotNull(newNode.getNodeId());
        assertEquals(0, newNode.getHotness());
        assertEquals(1, newNode.getStatus());
        assertEquals(0, newNode.getDeleted());
        assertNotNull(newNode.getCreateTime());
        verify(knowledgeNodeMapper, times(1)).insert(any(KnowledgeNode.class));
    }

    @Test
    @DisplayName("创建知识节点失败时抛出异常")
    void createNode_Failure_ThrowsException() {
        // Given
        when(knowledgeNodeMapper.insert(any(KnowledgeNode.class))).thenReturn(0);

        KnowledgeNode newNode = new KnowledgeNode();
        newNode.setName("新知识节点");
        newNode.setType(1);

        // When & Then
        assertThrows(RuntimeException.class, () -> knowledgeService.createNode(newNode));
    }

    @Test
    @DisplayName("更新知识节点成功")
    void updateNode_Success() {
        // Given
        when(knowledgeNodeMapper.updateById(any(KnowledgeNode.class))).thenReturn(true);

        testNode.setName("更新的节点名称");

        // When
        boolean result = knowledgeService.updateNode(testNode);

        // Then
        assertTrue(result);
        assertNotNull(testNode.getUpdateTime());
        verify(knowledgeNodeMapper, times(1)).updateById(any(KnowledgeNode.class));
    }

    @Test
    @DisplayName("更新知识节点失败")
    void updateNode_Failure() {
        // Given
        when(knowledgeNodeMapper.updateById(any(KnowledgeNode.class))).thenReturn(false);

        // When
        boolean result = knowledgeService.updateNode(testNode);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("删除知识节点成功")
    void deleteNode_Success() {
        // Given
        when(knowledgeNodeMapper.selectByNodeId("node-uuid-001")).thenReturn(testNode);
        when(knowledgeNodeMapper.updateById(any(KnowledgeNode.class))).thenReturn(true);
        doNothing().when(knowledgeEdgeMapper).deleteByNodeId("node-uuid-001");

        // When
        boolean result = knowledgeService.deleteNode("node-uuid-001");

        // Then
        assertTrue(result);
        assertEquals(1, testNode.getDeleted());
        verify(knowledgeEdgeMapper, times(1)).deleteByNodeId("node-uuid-001");
    }

    @Test
    @DisplayName("删除知识节点 - 节点不存在")
    void deleteNode_NotFound() {
        // Given
        when(knowledgeNodeMapper.selectByNodeId("non-existent")).thenReturn(null);

        // When
        boolean result = knowledgeService.deleteNode("non-existent");

        // Then
        assertFalse(result);
        verify(knowledgeEdgeMapper, never()).deleteByNodeId(anyString());
    }

    @Test
    @DisplayName("根据ID获取知识节点详情成功")
    void getNodeByNodeId_Success() {
        // Given
        when(knowledgeNodeMapper.selectByNodeId("node-uuid-001")).thenReturn(testNode);

        // When
        KnowledgeNode result = knowledgeService.getNodeByNodeId("node-uuid-001");

        // Then
        assertNotNull(result);
        assertEquals("node-uuid-001", result.getNodeId());
        assertEquals("电信诈骗识别", result.getName());
    }

    @Test
    @DisplayName("根据ID获取知识节点详情 - 节点不存在")
    void getNodeByNodeId_NotFound() {
        // Given
        when(knowledgeNodeMapper.selectByNodeId("non-existent")).thenReturn(null);

        // When
        KnowledgeNode result = knowledgeService.getNodeByNodeId("non-existent");

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("分页查询知识节点列表成功")
    void getNodeList_Success() {
        // Given
        List<KnowledgeNode> nodes = new ArrayList<>();
        nodes.add(testNode);
        when(knowledgeNodeMapper.selectByType(eq(1), eq(1), eq(0), eq(10))).thenReturn(nodes);
        when(knowledgeNodeMapper.countByType(1, 1)).thenReturn(1);

        // When
        Map<String, Object> result = knowledgeService.getNodeList(1, 1, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.get("total"));
        assertNotNull(result.get("list"));
    }

    @Test
    @DisplayName("分页查询知识节点列表为空")
    void getNodeList_Empty() {
        // Given
        when(knowledgeNodeMapper.selectByType(any(), any(), anyInt(), anyInt())).thenReturn(new ArrayList<>());
        when(knowledgeNodeMapper.countByType(any(), any())).thenReturn(0);

        // When
        Map<String, Object> result = knowledgeService.getNodeList(1, 1, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(0, result.get("total"));
        assertTrue(((List<?>) result.get("list")).isEmpty());
    }

    @Test
    @DisplayName("模糊搜索知识节点成功")
    void searchNodes_Success() {
        // Given
        List<KnowledgeNode> nodes = new ArrayList<>();
        nodes.add(testNode);
        when(knowledgeNodeMapper.selectByKeyword(eq("电信"), any(), anyInt(), anyInt())).thenReturn(nodes);

        // When
        Map<String, Object> result = knowledgeService.searchNodes("电信", 1, 1, 10);

        // Then
        assertNotNull(result);
        assertNotNull(result.get("list"));
    }

    @Test
    @DisplayName("创建知识边成功")
    void createEdge_Success() {
        // Given
        when(knowledgeEdgeMapper.insert(any(KnowledgeEdge.class))).thenReturn(1);

        KnowledgeEdge newEdge = new KnowledgeEdge();
        newEdge.setSourceNodeId("source-node");
        newEdge.setTargetNodeId("target-node");
        newEdge.setEdgeType(1);

        // When
        String edgeId = knowledgeService.createEdge(newEdge);

        // Then
        assertNotNull(edgeId);
        assertNotNull(newEdge.getEdgeId());
        assertEquals(1.0, newEdge.getWeight());
        assertEquals(1, newEdge.getStatus());
        verify(knowledgeEdgeMapper, times(1)).insert(any(KnowledgeEdge.class));
    }

    @Test
    @DisplayName("更新知识边成功")
    void updateEdge_Success() {
        // Given
        when(knowledgeEdgeMapper.updateById(any(KnowledgeEdge.class))).thenReturn(true);

        testEdge.setWeight(2.0);

        // When
        boolean result = knowledgeService.updateEdge(testEdge);

        // Then
        assertTrue(result);
        verify(knowledgeEdgeMapper, times(1)).updateById(any(KnowledgeEdge.class));
    }

    @Test
    @DisplayName("删除知识边成功")
    void deleteEdge_Success() {
        // Given
        when(knowledgeEdgeMapper.deleteByEdgeId("edge-uuid-001")).thenReturn(true);

        // When
        boolean result = knowledgeService.deleteEdge("edge-uuid-001");

        // Then
        assertTrue(result);
        verify(knowledgeEdgeMapper, times(1)).deleteByEdgeId("edge-uuid-001");
    }

    @Test
    @DisplayName("获取节点的入边列表")
    void getInEdges_Success() {
        // Given
        List<KnowledgeEdge> edges = new ArrayList<>();
        edges.add(testEdge);
        when(knowledgeEdgeMapper.selectInEdges(eq("node-uuid-002"), any())).thenReturn(edges);

        // When
        List<KnowledgeEdge> result = knowledgeService.getInEdges("node-uuid-002", 1);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取节点的出边列表")
    void getOutEdges_Success() {
        // Given
        List<KnowledgeEdge> edges = new ArrayList<>();
        edges.add(testEdge);
        when(knowledgeEdgeMapper.selectOutEdges(eq("node-uuid-001"), any())).thenReturn(edges);

        // When
        List<KnowledgeEdge> result = knowledgeService.getOutEdges("node-uuid-001", 1);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取邻居节点成功")
    void getNeighbors_Success() {
        // Given
        List<KnowledgeNode> neighbors = new ArrayList<>();
        KnowledgeNode neighbor = new KnowledgeNode();
        neighbor.setNodeId("node-uuid-002");
        neighbor.setName("邻居节点");
        neighbors.add(neighbor);
        when(knowledgeNodeMapper.selectNeighbors(eq("node-uuid-001"), any())).thenReturn(neighbors);

        // When
        List<KnowledgeNode> result = knowledgeService.getNeighbors("node-uuid-001", 1);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("node-uuid-002", result.get(0).getNodeId());
    }

    @Test
    @DisplayName("根据诈骗类型获取相关知识")
    void getRelatedKnowledgeByFraudType_Success() {
        // Given
        List<KnowledgeNode> knowledge = new ArrayList<>();
        knowledge.add(testNode);
        when(knowledgeNodeMapper.selectByFraudType(eq(1L), eq(5))).thenReturn(knowledge);

        // When
        List<KnowledgeNode> result = knowledgeService.getRelatedKnowledgeByFraudType(1L, 5);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取热度最高的节点")
    void getHotNodes_Success() {
        // Given
        List<KnowledgeNode> hotNodes = new ArrayList<>();
        hotNodes.add(testNode);
        when(knowledgeNodeMapper.selectHotNodes(eq(1), eq(1), eq(10))).thenReturn(hotNodes);

        // When
        List<KnowledgeNode> result = knowledgeService.getHotNodes(1, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(100, result.get(0).getHotness());
    }
}
