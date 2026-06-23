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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setUserId(user.getId());

        int result = postMapper.save(post);
        if (result > 0) {
            redirectAttributes.addFlashAttribute("message", "帖子发布成功！");
        } else {
            redirectAttributes.addFlashAttribute("error", "帖子发布失败，请重试");
        }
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

    // 新增：显示编辑帖子页面
    @GetMapping("/edit-post")
    public String editPostPage(@RequestParam int id,
                               Model model,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Post post = postMapper.findById(id);
        if (post == null) {
            redirectAttributes.addFlashAttribute("error", "❌ 帖子不存在");
            return "redirect:/home";
        }

        // 检查是否是作者本人
        if (!post.getUserId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "❌ 您没有权限编辑此帖子");
            return "redirect:/home";
        }

        model.addAttribute("post", post);
        return "editPost";
    }

    // 新增：处理编辑帖子
    @PostMapping("/edit-post")
    public String editPost(@RequestParam int id,
                           @RequestParam String title,
                           @RequestParam String content,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        // 先检查帖子是否存在且属于当前用户
        Post existingPost = postMapper.findById(id);
        if (existingPost == null) {
            redirectAttributes.addFlashAttribute("error", "❌ 帖子不存在");
            return "redirect:/home";
        }

        if (!existingPost.getUserId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "❌ 您没有权限编辑此帖子");
            return "redirect:/home";
        }

        // 更新帖子
        Post post = new Post();
        post.setId(id);
        post.setTitle(title);
        post.setContent(content);
        post.setUserId(user.getId());

        int result = postMapper.update(post);
        if (result > 0) {
            redirectAttributes.addFlashAttribute("message", "✅ 帖子更新成功！");
        } else {
            redirectAttributes.addFlashAttribute("error", "❌ 帖子更新失败，请重试");
        }

        return "redirect:/post-detail?id=" + id;
    }

    // 删除帖子 - 完善版本
    @PostMapping("/delete-post")
    public String deletePost(@RequestParam int postId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");

        // 检查用户是否登录
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "请先登录");
            return "redirect:/login";
        }

        // 先检查帖子是否存在且属于当前用户
        Post post = postMapper.findById(postId);
        if (post == null) {
            redirectAttributes.addFlashAttribute("error", "帖子不存在");
            return "redirect:/home";
        }

        // 验证是否是自己的帖子
        if (!post.getUserId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "您没有权限删除此帖子");
            return "redirect:/home";
        }

        // 执行删除
        int result = postMapper.delete(postId, user.getId());
        if (result > 0) {
            // 同时删除该帖子的所有评论（级联删除）
            // 如果数据库设置了 ON DELETE CASCADE，这步可以省略
            redirectAttributes.addFlashAttribute("message", "帖子删除成功");
        } else {
            redirectAttributes.addFlashAttribute("error", "删除失败，请重试");
        }

        return "redirect:/home";
    }
}