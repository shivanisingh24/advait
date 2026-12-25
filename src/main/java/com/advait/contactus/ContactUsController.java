/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.advait.contactus;

import com.advait.model.RequestCallbackFormBean;
import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 *
 * @author ubuntu
 */
@Controller
@RequestMapping("contact-us")
public class ContactUsController {
    
    private static final Logger logger = LoggerFactory.getLogger(ContactUsController.class);
    private static final Logger audit = LoggerFactory.getLogger("AUDIT");
    
    @Autowired
    private ContactUsDao dao;
      
    @GetMapping("/index")
    public String indexView(HttpServletRequest request, Model model){
        logger.info("This is an info log message : path : ContactUsController  - {}", request.getContextPath());
        model.addAttribute("contextPath", request.getContextPath());
        return "contactUs/contactUs";
    }
    
    @PostMapping("/submitRequestCallbackDetails")
    public String submitRequestCallbackDetails(HttpServletRequest request, @ModelAttribute RequestCallbackFormBean fromBean){
        String requestId = UUID.randomUUID().toString();
        audit.info("requestId={} received at {} from ip={}", requestId, Instant.now(), request.getRemoteAddr());
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("REQUEST_ID", requestId);
        params.put("FULL_NAME", fromBean.getName());
        params.put("EMAIL", fromBean.getEmail());
        params.put("SUBJECT", fromBean.getSubject());
        params.put("MESSAGE", fromBean.getMessage());
        params.put("CREATED_AT", Instant.now().toString());
        int ins=dao.insertUser(params);
        audit.info("requestId={} inserted={}", requestId, ins);
        return "redirect:/contact-us/index?sent=" + (ins > 0);
    }
}
