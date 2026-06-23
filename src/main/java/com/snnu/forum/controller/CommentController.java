package com.snnu.forum.controller;

import com.snnu.forum.entity.Comment;
import com.snnu.forum.entity.User;
import com.snnu.forum.mapper.CommentMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CommentController {

    @Autowired
    private CommentMapper commentMapper;

    @PostMapping("/add-comment")
    public String addComment(@RequestParam int postId,
                             @RequestParam String content,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(user.getId());
        comment.setContent(content);

        int result = commentMapper.save(comment);
        if (result > 0) {
            redirectAttributes.addFlashAttribute("message", "评论发表成功");
        } else {
            redirectAttributes.addFlashAttribute("error", "评论发表失败");
        }
        return "redirect:/post-detail?id=" + postId;
    }

    @PostMapping("/delete-comment")
    public String deleteComment(@RequestParam int commentId,
                                @RequestParam int postId,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");

        // 检查用户是否登录
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "请先登录");
            return "redirect:/login";
        }

        // 执行删除（Mapper中已经加了 userId 条件，确保只能删除自己的评论）
        int result = commentMapper.delete(commentId, user.getId());
        if (result > 0) {
            redirectAttributes.addFlashAttribute("message", "评论删除成功");
        } else {
            redirectAttributes.addFlashAttribute("error", "删除失败，您可能没有权限删除此评论");
        }

        return "redirect:/post-detail?id=" + postId;
    }
}