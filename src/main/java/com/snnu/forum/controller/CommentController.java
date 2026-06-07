package com.snnu.forum.controller;

import com.snnu.forum.entity.Comment;
import com.snnu.forum.entity.User;
import com.snnu.forum.mapper.CommentMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CommentController {

    @Autowired
    private CommentMapper commentMapper;

    @PostMapping("/add-comment")
    public String addComment(@RequestParam int postId,
                             @RequestParam String content,
                             HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(user.getId());
        comment.setContent(content);

        commentMapper.save(comment);
        return "redirect:/post-detail?id=" + postId;
    }

    @PostMapping("/delete-comment")
    public String deleteComment(@RequestParam int commentId,
                                @RequestParam int postId,
                                HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            commentMapper.delete(commentId, user.getId());
        }
        return "redirect:/post-detail?id=" + postId;
    }
}