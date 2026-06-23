// FavoriteController.java
package com.snnu.forum.controller;

import com.snnu.forum.entity.User;
import com.snnu.forum.mapper.FavoriteMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class FavoriteController {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @PostMapping("/favorite-post")
    public String favoritePost(@RequestParam int postId,
                               @RequestParam(required = false) String source,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        // 检查是否已经收藏
        int count = favoriteMapper.isFavorited(user.getId(), postId);
        if (count > 0) {
            // 取消收藏
            favoriteMapper.removeFavorite(user.getId(), postId);
            redirectAttributes.addFlashAttribute("message", "已取消收藏");
        } else {
            // 添加收藏
            favoriteMapper.addFavorite(user.getId(), postId);
            redirectAttributes.addFlashAttribute("message", "收藏成功！");
        }

        // 返回来源页面
        if ("profile".equals(source)) {
            return "redirect:/profile/" + user.getId();
        } else if ("detail".equals(source)) {
            return "redirect:/post-detail?id=" + postId;
        }
        return "redirect:/home";
    }
}