package com.tms.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.tms.user.dto.UserLoginDTO;
import com.tms.user.dto.UserRegisterDTO;
import com.tms.user.entity.User;
import com.tms.user.mapper.UserMapper;
import com.tms.user.service.impl.UserServiceImpl;
import com.tms.user.vo.UserLoginVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        // Manually inject baseMapper because @InjectMocks sometimes fails with inherited fields in generic classes
        ReflectionTestUtils.setField(userService, "baseMapper", userMapper);
    }

    @Test
    void testRegister_Success() {
        // Arrange
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setMobile("13800138000");
        dto.setPassword("123456");
        dto.setUserType(1); // 1: 货主

        // Mock user not existing
        // ServiceImpl.getOne calls baseMapper.selectOne
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(null);
        
        // Mock insert
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(100L); // Simulate DB generated ID
            return 1;
        });

        // Act
        Long userId = userService.register(dto);

        // Assert
        assertNotNull(userId);
        assertEquals(100L, userId);
        
        // Verify insert was called once
        verify(userMapper, times(1)).insert(any(User.class));
    }

    @Test
    void testRegister_Fail_UserExists() {
        // Arrange
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setMobile("13800138000");

        // Mock user exists
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setMobile("13800138000");
        
        // Stub both 1-arg and 2-arg versions of selectOne to be safe
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(existingUser);
        try {
            // Try to stub 2-arg method if it exists/compiles
            when(userMapper.selectOne(any(Wrapper.class), anyBoolean())).thenReturn(existingUser);
        } catch (Exception e) {
            // Ignore if method not found at compile time (but reflection showed it)
        }

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.register(dto);
        });

        assertEquals("该手机号已注册", exception.getMessage());
        
        // Verify insert was NEVER called
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void testLogin_Success() {
        // Arrange
        UserLoginDTO dto = new UserLoginDTO();
        dto.setMobile("13800138000");
        dto.setPassword("123456");

        User user = new User();
        user.setId(1L);
        user.setMobile("13800138000");
        user.setPassword("123456");
        user.setStatus(1); // Enabled
        user.setUsername("Test User");

        // Stub both 1-arg and 2-arg versions of selectOne to be safe
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(user);
        try {
            when(userMapper.selectOne(any(Wrapper.class), anyBoolean())).thenReturn(user);
        } catch (Exception e) {}

        // Act
        UserLoginVO vo = userService.login(dto);

        // Assert
        assertNotNull(vo);
        assertEquals("Test User", vo.getUsername());
        assertNotNull(vo.getToken());
    }

    @Test
    void testLogin_Fail_UserNotFound() {
        // Arrange
        UserLoginDTO dto = new UserLoginDTO();
        dto.setMobile("13800138000");
        dto.setPassword("123456");

        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(null);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.login(dto);
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void testLogin_Fail_WrongPassword() {
        // Arrange
        UserLoginDTO dto = new UserLoginDTO();
        dto.setMobile("13800138000");
        dto.setPassword("wrong_password");

        User user = new User();
        user.setId(1L);
        user.setMobile("13800138000");
        user.setPassword("123456");
        user.setStatus(1);

        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(user);
        try {
            when(userMapper.selectOne(any(Wrapper.class), anyBoolean())).thenReturn(user);
        } catch (Exception e) {}

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.login(dto);
        });

        assertEquals("密码错误", exception.getMessage());
    }

    @Test
    void testLogin_Fail_UserDisabled() {
        // Arrange
        UserLoginDTO dto = new UserLoginDTO();
        dto.setMobile("13800138000");
        dto.setPassword("123456");

        User user = new User();
        user.setId(1L);
        user.setMobile("13800138000");
        user.setPassword("123456");
        user.setStatus(0); // Disabled

        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(user);
        try {
            when(userMapper.selectOne(any(Wrapper.class), anyBoolean())).thenReturn(user);
        } catch (Exception e) {}

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.login(dto);
        });

        assertEquals("账号已被禁用", exception.getMessage());
    }
}
