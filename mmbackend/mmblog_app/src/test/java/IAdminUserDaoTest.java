package com.panr.mmblog.infrastructure.dao;


import com.panr.mmblog.infrastructure.dao.po.AdminUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * IAdminUserDao 测试类
 * 测试各种查询方法的功能正确性
 */
@SpringBootTest
// 激活测试环境的配置（比如使用h2数据库）
@ActiveProfiles("test")
// 测试完成后自动回滚数据，避免污染测试库
@Transactional
public class IAdminUserDaoTest {

    @Autowired
    private IAdminUserDao adminUserDao;

    // 测试用的测试数据
    private AdminUser testAdminUser;

    /**
     * 每个测试方法执行前，先插入一条测试数据
     */
    @BeforeEach
    void setUp() {
        // 构造测试用户
        testAdminUser = new AdminUser();
        testAdminUser.setUserId("test_user_001");
        testAdminUser.setUsername("test_admin");
        testAdminUser.setPassword("123456");
        testAdminUser.setStatus(1); // 1=启用，0=禁用
        // 插入测试数据到数据库
        adminUserDao.insert(testAdminUser);
    }

    /**
     * 测试根据ID查询
     */
    @Test
    void testQueryById() {
        // 1. 先通过userId查询到对象，获取主键ID
        AdminUser userByUserId = adminUserDao.queryByUserId("test_user_001");
        assertNotNull(userByUserId, "插入的测试用户应该存在");
        Long id = userByUserId.getId();

        // 2. 根据ID查询
        AdminUser result = adminUserDao.queryById(id);

        // 3. 断言结果正确
        assertNotNull(result, "根据ID查询应该返回非空对象");
        assertEquals("test_admin", result.getUsername(), "用户名应该匹配");
        assertEquals(1, result.getStatus(), "状态应该是启用");
    }

    /**
     * 测试根据用户ID（userId）查询
     */

    /**
     * 测试根据用户名查询
     */
    @Test
    void testQueryByUsername() {
        AdminUser result = adminUserDao.queryByUsername("test_admin");

        assertNotNull(result);
        assertEquals("test_user_001", result.getUserId());
        assertEquals(1, result.getStatus());
    }

    /**
     * 测试查询启用状态的用户列表
     */
    @Test
    void testQueryEnabledUsers() {
        List<AdminUser> enabledUsers = adminUserDao.queryEnabledUsers();

        // 至少包含我们插入的测试用户
        assertTrue(enabledUsers.size() >= 1);
        // 验证列表中所有用户状态都是启用（1）
        enabledUsers.forEach(user -> assertEquals(1, user.getStatus()));
    }

    /**
     * 测试根据状态查询用户列表
     */
    @Test
    void testQueryByStatus() {
        // 测试查询启用状态（1）
        List<AdminUser> enabledList = adminUserDao.queryByStatus(1);
        assertTrue(enabledList.size() >= 1);

        // 测试查询禁用状态（0）（应该为空）
        List<AdminUser> disabledList = adminUserDao.queryByStatus(0);
        assertTrue(disabledList.isEmpty());
    }

    /**
     * 测试查询所有用户
     */
    @Test
    void testQueryAll() {
        List<AdminUser> allUsers = adminUserDao.queryAll();

        // 至少包含我们插入的测试用户
        assertTrue(allUsers.size() >= 1);
        // 验证存在测试用户
        boolean hasTestUser = allUsers.stream()
                .anyMatch(user -> "test_admin".equals(user.getUsername()));
        assertTrue(hasTestUser);
    }

    /**
     * 测试用户名+密码登录验证
     */
    @Test
    void testQueryByUsernameAndPassword() {
        // 正确的用户名和密码
        AdminUser successResult = adminUserDao.queryByUsernameAndPassword("test_admin", "123456");
        assertNotNull(successResult, "正确的用户名密码应该查询到用户");

        // 错误的密码
        AdminUser failResult = adminUserDao.queryByUsernameAndPassword("test_admin", "wrong_pwd");
        assertNull(failResult, "错误的密码应该返回null");

        // 错误的用户名
        AdminUser wrongUserResult = adminUserDao.queryByUsernameAndPassword("wrong_user", "123456");
        assertNull(wrongUserResult, "错误的用户名应该返回null");
    }
}