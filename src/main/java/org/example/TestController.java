package org.example;

import org.example.model.MyEmployee;
import org.example.service.TestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TestController {

    private final TestService testService;

    // Constructor injection — recommended over @Autowired field injection
    public TestController(TestService testService) {
        this.testService = testService;
    }

    @GetMapping("/about")
    public String GetMessage() {
        return "Hi Shailesh";
    }

    @GetMapping("/allemployees")
    public List<MyEmployee> getAllEmployee(){
        return this.testService.getAllEmployee();
    }


}
