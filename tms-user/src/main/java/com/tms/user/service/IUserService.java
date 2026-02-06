package com.tms.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tms.user.dto.UserLoginDTO;
import com.tms.user.dto.UserRegisterDTO;
import com.tms.user.entity.User;
import com.tms.user.vo.UserLoginVO;

public interface IUserService extends IService<User> {
    /**
     * 用户注册
     * @param dto 注册信息
     * @return 注册成功的用户ID
     */
    Long register(UserRegisterDTO dto);

    /**
     * 用户登录
     * @param dto 登录信息
     * @return 用户登录信息（含token）
     */
    UserLoginVO login(UserLoginDTO dto);
}
