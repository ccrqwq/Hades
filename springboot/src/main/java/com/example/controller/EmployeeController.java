package com.example.controller;

import com.example.common.Result;
import com.example.entity.Employee;
import com.example.service.EmployeeService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.websocket.server.PathParam;
import org.apache.ibatis.annotations.Delete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employee")
public class EmployeeController {
    @Resource
    private EmployeeService employeeService;
    @PostMapping("/add")
    public Result add(@RequestBody Employee employee){
        employeeService.add(employee);
        return Result.success();
    }
    @PutMapping("/update")
    public Result update(@RequestBody Employee employee){
        employeeService.update(employee);
        return Result.success();
    }
    @DeleteMapping("/deleteid/{id}")
    public Result deleteid(@PathVariable Integer id){
        employeeService.deleteid(id);
        return Result.success();
    }
    @DeleteMapping("/deletebatch")
    public Result deleteid(@RequestBody List<Integer> ids){
        employeeService.deletebatch(ids);
        return Result.success();
    }
    @GetMapping("/selectall")
    public Result selectAll(Employee employee){
        List<Employee> list = employeeService.selectAll(employee);
        return Result.success(list);
    }
    @GetMapping("/selectid/{id}")
    public Result selectid(@PathVariable Integer id){
        Employee employee= employeeService.selectid(id);
        return Result.success(employee);
    }
    @GetMapping("/selectone")
    public Result selectone(@RequestParam Integer id){
        Employee employee= employeeService.selectid(id);
        return Result.success(employee);
    }
//    @GetMapping("/selectlist")
//    public Result selectlist(Employee employee){
//        List<Employee> list = employeeService.selectlist(employee);
//        return Result.success(employee);
//    }
    @GetMapping("/selectpage")
    public Result selectlist(
                             Employee employee,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "3") Integer pageSize){
            PageInfo<Employee> pageInfo = employeeService.selectPage(employee,pageNum,pageSize);
        return Result.success(pageInfo);
    }
}
