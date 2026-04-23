package com.example.membermanagement.home;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // 홈 화면은 이후 기능 확장(가입/로그인/회원목록) 시 기준점이 됩니다.
    @GetMapping("/")
    public String home() {
        return "home";
    }
}
