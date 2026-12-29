package com.hr.hr_system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    
    @GetMapping("/")
    public String root() {
        return "login";
    }
    
    @GetMapping("/login")
    public String login() {
        return "login";
    }
    
    @GetMapping("/index")
    public String index() {
        return "index";
    }
    
    @GetMapping("/employees")
    public String employees() {
        return "employees";
    }
    
    @GetMapping("/attendance")
    public String attendance() {
        return "attendance";
    }
    
    @GetMapping("/salary")
    public String salary() {
        return "salary";
    }
    
    @GetMapping("/employee-profile")
    public String employeeProfile() {
        return "employee-profile";
    }
    
    @GetMapping("/users")
    public String users() {
        return "users";
    }
    
    @GetMapping("/register")
    public String register() {
        return "register";
    }
}