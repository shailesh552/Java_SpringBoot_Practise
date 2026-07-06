package org.example.service;

import org.example.model.MyEmployee;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TestService {

    private final List<MyEmployee> employeeList = new ArrayList<>(20);

    public TestService() {
        MyEmployee e1 = new MyEmployee(1, "shailesh", 1234);
        MyEmployee e2 = new MyEmployee(2, "akhilesh", 3456);
        employeeList.add(e1);
        employeeList.add(e2);
    }

 
    public List<MyEmployee> getAllEmployee(){
        return this.employeeList;
    }


}
