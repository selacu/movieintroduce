package com.example.filmrcs.controller;

import com.example.filmrcs.entity.LotteryRecord;
import com.example.filmrcs.entity.PrizeType;
import com.example.filmrcs.entity.User;
import com.example.filmrcs.service.LotteryService;
import com.example.filmrcs.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/lottery")
public class LotteryController {

    private final LotteryService lotteryService;
    private final UserService userService;

    @Autowired
    public LotteryController(LotteryService lotteryService, UserService userService) {
        this.lotteryService = lotteryService;
        this.userService = userService;
    }

    @GetMapping("")
    public String lotteryPage(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || 
            "anonymousUser".equals(authentication.getName())) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        Optional<User> userOptional = userService.findByUsername(username);
        
        if (userOptional.isEmpty()) {
            return "redirect:/login";
        }

        User user = userOptional.get();
        int remainingCount = lotteryService.getRemainingLotteryCount(user);
        List<PrizeType> prizePool = lotteryService.getPrizePool();
        List<LotteryRecord> records = lotteryService.getUserLotteryRecords(user);

        model.addAttribute("user", user);
        model.addAttribute("remainingCount", remainingCount);
        model.addAttribute("canLottery", remainingCount > 0);
        model.addAttribute("prizePool", prizePool);
        model.addAttribute("lotteryRecords", records);

        return "lottery";
    }

    @PostMapping("/spin")
    @ResponseBody
    public Map<String, Object> spin() {
        Map<String, Object> result = new HashMap<>();
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || 
            "anonymousUser".equals(authentication.getName())) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        String username = authentication.getName();
        Optional<User> userOptional = userService.findByUsername(username);
        
        if (userOptional.isEmpty()) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        User user = userOptional.get();
        
        if (!lotteryService.canLottery(user)) {
            result.put("success", false);
            result.put("message", "您的抽奖次数已用完");
            return result;
        }

        try {
            LotteryService.LotteryResult lotteryResult = lotteryService.lottery(user);
            result.put("success", true);
            result.put("prizeType", lotteryResult.getPrizeType().name());
            result.put("prizeDescription", lotteryResult.getPrizeDescription());
            result.put("segmentIndex", lotteryResult.getSegmentIndex());
            result.put("prizeValue", lotteryResult.getPrizeType().getValue());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return result;
    }
}
