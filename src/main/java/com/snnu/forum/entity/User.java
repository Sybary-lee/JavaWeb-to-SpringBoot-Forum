package com.snnu.forum.entity;

import lombok.Data;
import java.util.Date;

@Data
public class User {
    private Integer id;
    private String username;
    private String password;
    private String email;
    private String avatar;      // 头像路径
    private String signature;   // 个性签名
    private String bio;         // 个人简介
    private Date createdAt;
}