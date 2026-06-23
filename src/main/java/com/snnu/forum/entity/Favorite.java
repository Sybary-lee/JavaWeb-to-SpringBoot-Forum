// Favorite.java
package com.snnu.forum.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Favorite {
    private Integer id;
    private Integer userId;
    private Integer postId;
    private Date createdAt;
    private String postTitle;
    private String postUsername;
    private Date postCreatedAt;
}
