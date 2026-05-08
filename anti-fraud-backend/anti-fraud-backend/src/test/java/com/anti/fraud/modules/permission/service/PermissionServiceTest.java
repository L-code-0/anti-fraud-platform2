package com.anti.fraud.modules.permission.service;

import com.anti.fraud.modules.permission.dto.PermissionDTO;
import com.anti.fraud.modules.permission.dto.PermissionQueryDTO;
import com.anti.fraud.modules.permission.entity.Permission;
import com.anti.fraud.modules.permission.entity.Role;
import com.anti.fraud.modules.permission.mapper.PermissionMapper;
import com.anti.fraud.modules.permission.mapper.RoleMapper;
import com.anti.fraud.modules.permission.service.impl.PermissionServiceImpl;
import com.anti.fraud.modules.permission.vo.PermissionVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 权限服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("权限服务测试")
class PermissionServiceTest {

    @Mock
    private PermissionMapper permissionMapper;

    @Mock
    private RoleMapper roleMapper;

    @InjectMocks
    private PermissionServiceImpl permissionService;

    private Permission testPermission;
    private PermissionVO testPermissionVO;
    private Role testRole;

    @BeforeEach
    void setUp() {
        testPermission = new Permission();
        testPermission.setId(1L);
        testPermission.setName("用户管理");
        testPermission.setCode("system:user");
        testPermission.setType(1); // 菜单
        testPermission.setParentId(0L);
        testPermission.setPath("/user");
        testPermission.setComponent("system/User.vue");
        testPermission.setIcon("user");
        testPermission.setSort(1);
        testPermission.setStatus(1);
        testPermission.setCreateTime(LocalDateTime.now());

        testPermissionVO = new PermissionVO();
        testPermissionVO.setId(1L);
        testPermissionVO.setName("用户管理");
        testPermissionVO.setCode("system:user");
        testPermissionVO.setType(1);
        testPermissionVO.setParentId(0L);

        testRole = new Role();
        testRole.setId(1L);
        testRole.setName("管理员");
        testRole.setCode("admin");
        testRole.setStatus(1);
    }

    @Test
    @DisplayName("分页查询权限列表成功")
    void queryPage_Success() {
        // Given
        PermissionQueryDTO queryDTO = new PermissionQueryDTO();
        queryDTO.setPageNum(1);
        queryDTO.setPageSize(10);

        List<Permission> permissions = Arrays.asList(testPermission);
        Page<Permission> page = new Page<>(1, 10);
        page.setRecords(permissions);
        page.setTotal(1);

        when(permissionMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(page);

        // When
        Page<PermissionVO> result = permissionService.queryPage(queryDTO);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotal());
    }

    @Test
    @DisplayName("分页查询权限列表-按名称模糊搜索")
    void queryPage_SearchByName() {
        // Given
        PermissionQueryDTO queryDTO = new PermissionQueryDTO();
        queryDTO.setPageNum(1);
        queryDTO.setPageSize(10);
        queryDTO.setName("用户");

        List<Permission> permissions = Arrays.asList(testPermission);
        Page<Permission> page = new Page<>(1, 10);
        page.setRecords(permissions);
        page.setTotal(1);

        when(permissionMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(page);

        // When
        Page<PermissionVO> result = permissionService.queryPage(queryDTO);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("根据ID查询权限详情成功")
    void getById_Success() {
        // Given
        when(permissionMapper.selectById(1L)).thenReturn(testPermission);

        // When
        PermissionVO result = permissionService.getById(1L);

        // Then
        assertNotNull(result);
        assertEquals("用户管理", result.getName());
    }

    @Test
    @DisplayName("根据ID查询权限详情-权限不存在")
    void getById_NotFound() {
        // Given
        when(permissionMapper.selectById(999L)).thenReturn(null);

        // When
        PermissionVO result = permissionService.getById(999L);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("创建权限成功")
    void create_Success() {
        // Given
        PermissionDTO dto = new PermissionDTO();
        dto.setName("新权限");
        dto.setCode("system:new");
        dto.setType(1);
        dto.setPath("/new");

        when(permissionMapper.insert(any(Permission.class))).thenReturn(1);

        // When
        boolean result = permissionService.create(dto);

        // Then
        assertTrue(result);
        verify(permissionMapper, times(1)).insert(any(Permission.class));
    }

    @Test
    @DisplayName("创建权限失败")
    void create_Failure() {
        // Given
        PermissionDTO dto = new PermissionDTO();
        dto.setName("新权限");

        when(permissionMapper.insert(any(Permission.class))).thenReturn(0);

        // When
        boolean result = permissionService.create(dto);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("更新权限成功")
    void update_Success() {
        // Given
        PermissionDTO dto = new PermissionDTO();
        dto.setId(1L);
        dto.setName("更新后的权限");
        dto.setCode("system:user");
        dto.setType(1);

        when(permissionMapper.updateById(any(Permission.class))).thenReturn(1);

        // When
        boolean result = permissionService.update(dto);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("更新权限-ID为空")
    void update_IdIsNull() {
        // Given
        PermissionDTO dto = new PermissionDTO();
        dto.setName("更新后的权限");

        // When
        boolean result = permissionService.update(dto);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("删除权限成功")
    void delete_Success() {
        // Given
        when(permissionMapper.deleteById(1L)).thenReturn(1);

        // When
        boolean result = permissionService.delete(1L);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("删除权限失败")
    void delete_Failure() {
        // Given
        when(permissionMapper.deleteById(999L)).thenReturn(0);

        // When
        boolean result = permissionService.delete(999L);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("根据用户ID查询权限编码列表")
    void getPermissionCodesByUserId_Success() {
        // Given
        Long userId = 1L;
        List<String> codes = Arrays.asList("system:user", "system:role");
        
        when(permissionMapper.selectPermissionCodesByUserId(userId)).thenReturn(codes);

        // When
        List<String> result = permissionService.getPermissionCodesByUserId(userId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("system:user"));
    }

    @Test
    @DisplayName("根据用户ID查询权限编码列表-无权限")
    void getPermissionCodesByUserId_NoPermissions() {
        // Given
        Long userId = 999L;
        when(permissionMapper.selectPermissionCodesByUserId(userId)).thenReturn(Collections.emptyList());

        // When
        List<String> result = permissionService.getPermissionCodesByUserId(userId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("根据用户ID查询菜单权限树")
    void getMenuTreeByUserId_Success() {
        // Given
        Long userId = 1L;
        List<PermissionVO> menus = Arrays.asList(testPermissionVO);
        
        when(permissionMapper.selectMenuTreeByUserId(userId)).thenReturn(menus);

        // When
        List<PermissionVO> result = permissionService.getMenuTreeByUserId(userId);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("查询所有菜单权限树")
    void getAllMenuTree_Success() {
        // Given
        List<PermissionVO> menus = Arrays.asList(testPermissionVO);
        when(permissionMapper.selectAllMenuTree()).thenReturn(menus);

        // When
        List<PermissionVO> result = permissionService.getAllMenuTree();

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("根据角色ID查询权限ID列表")
    void getPermissionIdsByRoleId_Success() {
        // Given
        Long roleId = 1L;
        List<Long> permissionIds = Arrays.asList(1L, 2L, 3L);
        
        when(permissionMapper.selectPermissionIdsByRoleId(roleId)).thenReturn(permissionIds);

        // When
        List<Long> result = permissionService.getPermissionIdsByRoleId(roleId);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("分配权限给角色成功")
    void assignPermissions_Success() {
        // Given
        Long roleId = 1L;
        List<Long> permissionIds = Arrays.asList(1L, 2L, 3L);
        
        when(permissionMapper.deleteRolePermissions(roleId)).thenReturn(1);
        when(permissionMapper.insertRolePermissions(roleId, permissionIds)).thenReturn(3);

        // When
        boolean result = permissionService.assignPermissions(roleId, permissionIds);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("检查用户是否拥有指定权限-有权限")
    void hasPermission_HasPermission() {
        // Given
        Long userId = 1L;
        String permissionCode = "system:user";
        List<String> codes = Arrays.asList("system:user", "system:role");
        
        when(permissionMapper.selectPermissionCodesByUserId(userId)).thenReturn(codes);

        // When
        boolean result = permissionService.hasPermission(userId, permissionCode);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("检查用户是否拥有指定权限-无权限")
    void hasPermission_NoPermission() {
        // Given
        Long userId = 1L;
        String permissionCode = "system:admin";
        List<String> codes = Arrays.asList("system:user");
        
        when(permissionMapper.selectPermissionCodesByUserId(userId)).thenReturn(codes);

        // When
        boolean result = permissionService.hasPermission(userId, permissionCode);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("检查用户是否拥有指定角色-有角色")
    void hasRole_HasRole() {
        // Given
        Long userId = 1L;
        String roleCode = "admin";
        Role userRole = new Role();
        userRole.setId(1L);
        userRole.setCode("admin");
        
        when(roleMapper.selectByUserId(userId)).thenReturn(userRole);

        // When
        boolean result = permissionService.hasRole(userId, roleCode);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("检查用户是否拥有指定角色-无角色")
    void hasRole_NoRole() {
        // Given
        Long userId = 1L;
        String roleCode = "superadmin";
        
        when(roleMapper.selectByUserId(userId)).thenReturn(null);

        // When
        boolean result = permissionService.hasRole(userId, roleCode);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("权限类型测试")
    void permissionType_Test() {
        // 权限类型: 1-菜单, 2-按钮, 3-接口
        testPermission.setType(1);
        assertEquals(1, testPermission.getType());
        
        testPermission.setType(2);
        assertEquals(2, testPermission.getType());
    }

    @Test
    @DisplayName("权限状态测试")
    void permissionStatus_Test() {
        // 权限状态: 0-禁用, 1-启用
        testPermission.setStatus(1);
        assertEquals(1, testPermission.getStatus());
        
        testPermission.setStatus(0);
        assertEquals(0, testPermission.getStatus());
    }
}
