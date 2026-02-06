package com.tms.user.controller;

import com.tms.common.core.Result;
import com.tms.user.dto.UserLoginDTO;
import com.tms.user.dto.UserRegisterDTO;
import com.tms.user.service.IUserService;
import com.tms.user.vo.UserLoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private IUserService userService;

    @PostMapping("/register")
    public Result<Long> register(@RequestBody UserRegisterDTO dto) {
        try {
            Long userId = userService.register(dto);
            return Result.ok(userId);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/login")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO dto) {
        try {
            UserLoginVO vo = userService.login(dto);
            return Result.ok(vo);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }
}
