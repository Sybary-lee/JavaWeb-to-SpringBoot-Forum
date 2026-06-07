package com.snnu.forum.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Post {
    private Integer id;
    private Integer userId;
    private String title;
    private String content;
    private Date createdAt;

    // 扩展字段（不存数据库）
    private String username;
}