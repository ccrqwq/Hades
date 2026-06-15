package com.example.service;

import com.example.entity.Employee;
import com.example.mapper.EmployeeMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {
    @Resource
    private EmployeeMapper employeeMapper;
    public void add(Employee employee) {
        employeeMapper.add(employee);
    }
    public void deleteid(Integer id) {
        employeeMapper.deleteid(id);
    }
    public void update(Employee employee) {
        employeeMapper.update(employee);
    }
    public Employee selectid(Integer id) {
        Employee list=employeeMapper.selectid(id);
        return list;
    }
    public List<Employee> selectAll(Employee employee) {
        List<Employee> list=employeeMapper.selectAll(employee);
        return list;
    }
    public PageInfo<Employee> selectPage(Employee employee,Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        List<Employee> list=employeeMapper.selectAll(employee);
        return PageInfo.of(list);
    }

    public void deletebatch(List<Integer> ids) {
        for(Integer id:ids){
            this.deleteid(id);
        }
    }
}
