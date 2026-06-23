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
    private Date updatedAt;      // 新增：更新时间
    private Integer likeCount;      // 点赞数
    private Integer favoriteCount;  // 收藏数

    // 扩展字段（不存数据库）
    private String username;
}