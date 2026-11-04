package com.uttarabank.bqrmerchantacquisition.common.header;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class FaviconController {

    @GetMapping("favicon.ico")
    @ResponseBody
    public void returnNoFavicon() {
        // Empty body to silence the 404 NoResourceFoundException for favicon.ico
        // The frontend already loads /images/favicon.png using the <link> tag.
    }
}
