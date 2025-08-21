package com.pcc.controller;

import com.pcc.constants.NavigationConstants;
import com.pcc.constants.WebConstants;
import com.pcc.service.AzureChatService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


@Controller
@RequiredArgsConstructor
public class ChatController {

    private final AzureChatService azureChatService;

    @GetMapping("/")
    public String indexPage(Model model) {
        model.addAttribute(WebConstants.WELCOME_MESSAGE_ATTRIBUTE, WebConstants.WELCOME_MESSAGE);
        return NavigationConstants.CHAT_VIEW;
    }

    @GetMapping("/chat")
    public String chatPage(Model model) {
        model.addAttribute(WebConstants.WELCOME_MESSAGE_ATTRIBUTE, WebConstants.WELCOME_MESSAGE);
        return NavigationConstants.CHAT_VIEW;
    }

    @GetMapping("/history")
    public String historyPage() {
        return NavigationConstants.HISTORY_VIEW;
    }

    @PostMapping("/chat/send")
    @ResponseBody
    public String sendMessage(@RequestParam String message, HttpSession session) {
        String sessionId = (String) session.getAttribute(WebConstants.SESSION_ID_ATTRIBUTE);
        if (sessionId == null) {
            sessionId = session.getId();
            session.setAttribute(WebConstants.SESSION_ID_ATTRIBUTE, sessionId);
        }
        return azureChatService.sendMessage(message, sessionId);
    }

}