// UserProfileController.java
package com.snnu.forum.controller;

import com.snnu.forum.entity.User;
import com.snnu.forum.entity.Post;
import com.snnu.forum.entity.Favorite;
import com.snnu.forum.entity.Like;
import com.snnu.forum.mapper.UserMapper;
import com.snnu.forum.mapper.PostMapper;
import com.snnu.forum.mapper.FavoriteMapper;
import com.snnu.forum.mapper.LikeMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Controller
public class UserProfileController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private LikeMapper likeMapper;

    // 显示个人主页
    @GetMapping("/profile/{userId}")
    public String userProfile(@PathVariable int userId, Model model, HttpSession session) {
        // 获取用户信息
        User user = userMapper.findById(userId);
        if (user == null) {
            return "redirect:/home";
        }

        // 获取用户发布的帖子
        List<Post> userPosts = postMapper.findByUserId(userId);

        // 获取用户收藏的帖子
        List<Favorite> favorites = favoriteMapper.findFavoritesByUserId(userId);

        // 获取用户点赞的帖子
        List<Like> likes = likeMapper.findLikesByUserId(userId);

        // 获取当前登录用户
        User currentUser = (User) session.getAttribute("user");
        boolean isOwner = currentUser != null && currentUser.getId().equals(userId);

        model.addAttribute("profileUser", user);
        model.addAttribute("userPosts", userPosts);
        model.addAttribute("favorites", favorites);
        model.addAttribute("likes", likes);
        model.addAttribute("isOwner", isOwner);
        model.addAttribute("postCount", userPosts != null ? userPosts.size() : 0);
        model.addAttribute("favoriteCount", favorites != null ? favorites.size() : 0);
        model.addAttribute("likeCount", likes != null ? likes.size() : 0);

        return "profile";
    }

    // 编辑个人资料页面
    @GetMapping("/profile/edit")
    public String editProfile(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 重新获取最新用户信息
        User user = userMapper.findById(currentUser.getId());
        model.addAttribute("user", user);
        return "editProfile";
    }

    // 更新个人资料
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam(required = false) String signature,
                                @RequestParam(required = false) String bio,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }

        User user = new User();
        user.setId(currentUser.getId());
        user.setSignature(signature);
        user.setBio(bio);

        int result = userMapper.updateProfile(user);
        if (result > 0) {
            // 更新session中的用户信息
            User updatedUser = userMapper.findById(currentUser.getId());
            session.setAttribute("user", updatedUser);
            redirectAttributes.addFlashAttribute("message", "个人资料更新成功！");
        } else {
            redirectAttributes.addFlashAttribute("error", "更新失败，请重试");
        }

        return "redirect:/profile/" + currentUser.getId();
    }

    @PostMapping("/profile/upload-avatar")
    public String uploadAvatar(@RequestParam("avatar") MultipartFile file,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 检查文件是否为空
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "请选择要上传的图片");
            return "redirect:/profile/edit";
        }

        // 检查文件大小（5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            redirectAttributes.addFlashAttribute("error", "图片太大！请选择小于 5MB 的图片");
            return "redirect:/profile/edit";
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            redirectAttributes.addFlashAttribute("error", "请上传图片文件");
            return "redirect:/profile/edit";
        }

        try {
            // 获取文件扩展名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // 生成唯一文件名
            String filename = UUID.randomUUID().toString() + extension;

            // 保存路径
            String uploadDir = System.getProperty("user.dir") + "/uploads/avatars/";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File destFile = new File(uploadDir + filename);
            file.transferTo(destFile);

            // 保存头像路径到数据库
            String avatarPath = "/avatars/" + filename;
            userMapper.updateAvatar(currentUser.getId(), avatarPath);

            // 更新session中的用户信息
            User updatedUser = userMapper.findById(currentUser.getId());
            session.setAttribute("user", updatedUser);

            redirectAttributes.addFlashAttribute("message", "✅ 头像上传成功！");
        } catch (IOException e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "❌ 头像上传失败：" + e.getMessage());
        }

        return "redirect:/profile/edit";
    }
}