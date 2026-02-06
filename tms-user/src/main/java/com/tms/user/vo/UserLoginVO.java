package com.tms.user.vo;

import lombok.Data;

@Data
public class UserLoginVO {
    private Long id;
    private String username;
    private String mobile;
    private Integer userType; // 1:货主 2:司机
    private String token;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public Integer getUserType() { return userType; }
    public void setUserType(Integer userType) { this.userType = userType; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
