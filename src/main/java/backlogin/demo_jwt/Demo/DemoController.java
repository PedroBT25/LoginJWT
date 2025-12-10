package backlogin.demo_jwt.Demo;

import lombok.RequiredArgsConstructor;


import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import backlogin.demo_jwt.Auth.AuthService;




@RestController
@RequestMapping("api/v1")
@RequiredArgsConstructor
public class DemoController {

    private final AuthService authService;
    @PostMapping(value = "demo")
    public String welcome(){
        return "Welcome from secure endpoint";
    }


}
