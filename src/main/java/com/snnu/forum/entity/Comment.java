package com.snnu.forum.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Comment {
    private Integer id;
    private Integer postId;
    private Integer userId;
    private String content;
    private Date createdAt;

    // 扩展字段
    private String username;
}