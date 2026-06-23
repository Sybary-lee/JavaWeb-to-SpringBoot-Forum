// LikeController.java
package com.snnu.forum.controller;

import com.snnu.forum.entity.User;
import com.snnu.forum.mapper.LikeMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LikeController {

    @Autowired
    private LikeMapper likeMapper;

    @PostMapping("/like-post")
    public String likePost(@RequestParam int postId,
                           @RequestParam(required = false) String source,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        // 检查是否已经点赞
        int count = likeMapper.isLiked(user.getId(), postId);
        if (count > 0) {
            // 取消点赞
            likeMapper.removeLike(user.getId(), postId);
            redirectAttributes.addFlashAttribute("message", "已取消点赞");
        } else {
            // 添加点赞
            likeMapper.addLike(user.getId(), postId);
            redirectAttributes.addFlashAttribute("message", "点赞成功！");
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