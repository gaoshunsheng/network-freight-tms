package com.tms.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tms.user.dto.UserLoginDTO;
import com.tms.user.dto.UserRegisterDTO;
import com.tms.user.service.IUserService;
import com.tms.user.vo.UserLoginVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import com.tms.user.TestTmsUserApplication;
import com.tms.common.config.SwaggerConfig;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class, properties = {
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@ContextConfiguration(classes = TestTmsUserApplication.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IUserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testRegister_Success() throws Exception {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setMobile("13800138000");
        dto.setPassword("123456");
        dto.setUserType(1);

        when(userService.register(any(UserRegisterDTO.class))).thenReturn(100L);

        mockMvc.perform(post("/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(100));
    }

    @Test
    void testRegister_Fail() throws Exception {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setMobile("13800138000");

        when(userService.register(any(UserRegisterDTO.class))).thenThrow(new RuntimeException("该手机号已注册"));

        mockMvc.perform(post("/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk()) // Controller returns 200 even on business error, but code is not 200
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("该手机号已注册"));
    }

    @Test
    void testLogin_Success() throws Exception {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setMobile("13800138000");
        dto.setPassword("123456");

        UserLoginVO vo = new UserLoginVO();
        vo.setId(1L);
        vo.setUsername("Test User");
        vo.setToken("test-token");

        when(userService.login(any(UserLoginDTO.class))).thenReturn(vo);

        mockMvc.perform(post("/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value("test-token"));
    }
}
