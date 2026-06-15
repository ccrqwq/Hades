package com.example.mapper;

import com.example.entity.Employee;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface EmployeeMapper {
    List<Employee> selectAll(Employee employee);
    Employee selectid(Integer id);

    void add(Employee employee);

    void update(Employee employee);
    @Delete("delete from `employe` where id=#{id}")
    void deleteid(Integer id);
}
