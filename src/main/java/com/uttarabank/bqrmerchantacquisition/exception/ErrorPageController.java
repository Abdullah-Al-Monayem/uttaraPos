package com.uttarabank.bqrmerchantacquisition.exception;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class ErrorPageController {

    @RequestMapping("/error/403")
    public String accessDenied() {
        return "error/403";
    }
}
