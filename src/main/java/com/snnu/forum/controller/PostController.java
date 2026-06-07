package com.snnu.forum.controller;

import com.snnu.forum.entity.Post;
import com.snnu.forum.entity.User;
import com.snnu.forum.mapper.CommentMapper;
import com.snnu.forum.mapper.PostMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PostController {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private CommentMapper commentMapper;

    // 主页 - 显示所有帖子
    @GetMapping("/home")
    public String home(Model model, HttpSession session) {
        // 检查登录
        if (session.getAttribute("user") == null) {
            return "redirect:/login";
        }

        model.addAttribute("posts", postMapper.findAllWithUser());
        return "home";
    }

    // 显示发布帖子页面
    @GetMapping("/new-post")
    public String newPostPage(HttpSession session) {
        if (session.getAttribute("user") == null) {
            return "redirect:/login";
        }
        return "newPost";
    }

    // 处理发布帖子
    @PostMapping("/new-post")
    public String newPost(@RequestParam String title,
                          @RequestParam String content,
                          HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setUserId(user.getId());

        postMapper.save(post);
        return "redirect:/home";
    }

    // 帖子详情页
    @GetMapping("/post-detail")
    public String postDetail(@RequestParam int id, Model model, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return "redirect:/login";
        }

        Post post = postMapper.findById(id);
        if (post == null) {
            return "redirect:/home";
        }

        model.addAttribute("post", post);
        model.addAttribute("comments", commentMapper.findByPostId(id));
        return "postDetail";
    }

    // 删除帖子
    @PostMapping("/delete-post")
    public String deletePost(@RequestParam int postId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            int result = postMapper.delete(postId, user.getId());
            System.out.println("删除帖子结果: " + result);  // 调试用
        }
        return "redirect:/home";
    }
}