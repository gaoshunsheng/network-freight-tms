package com.tms.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tms.user.dto.UserLoginDTO;
import com.tms.user.dto.UserRegisterDTO;
import com.tms.user.entity.User;
import com.tms.user.mapper.UserMapper;
import com.tms.user.service.IUserService;
import com.tms.user.vo.UserLoginVO;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public Long register(UserRegisterDTO dto) {
        // 1. 检查手机号是否存在
        User existUser = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getMobile, dto.getMobile()));
        if (existUser != null) {
            throw new RuntimeException("该手机号已注册");
        }

        // 2. 创建用户
        User user = new User();
        BeanUtil.copyProperties(dto, user);
        user.setStatus(1); // 默认启用
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        // 3. 保存
        this.save(user);
        
        return user.getId();
    }

    @Override
    public UserLoginVO login(UserLoginDTO dto) {
        // 1. 根据手机号查询用户
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getMobile, dto.getMobile()));
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 2. 校验密码 (暂为明文，生产环境需加密)
        if (!user.getPassword().equals(dto.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 3. 校验状态
        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }

        // 4. 生成Token (暂时使用UUID模拟，后续接入JWT)
        String token = UUID.randomUUID().toString().replace("-", "");

        // 5. 封装返回信息
        UserLoginVO vo = new UserLoginVO();
        BeanUtil.copyProperties(user, vo);
        vo.setToken(token);
        
        return vo;
    }
}
