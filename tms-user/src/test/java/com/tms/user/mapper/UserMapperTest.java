package com.tms.user.mapper;

import com.tms.user.TestTmsUserApplication;
import com.tms.user.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = TestTmsUserApplication.class)
@ActiveProfiles("test")
@ContextConfiguration(classes = TestTmsUserApplication.class)
@Transactional
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    @Test
    void testInsertAndSelect() {
        User user = new User();
        user.setMobile("13900000000");
        user.setPassword("123456");
        user.setUserType(1);
        user.setStatus(1);

        int rows = userMapper.insert(user);
        assertEquals(1, rows);
        assertNotNull(user.getId());

        User selectedUser = userMapper.selectById(user.getId());
        assertNotNull(selectedUser);
        assertEquals("13900000000", selectedUser.getMobile());
    }
}
