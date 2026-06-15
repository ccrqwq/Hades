package com.example.exception;

import com.example.common.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public Result error(Exception e){
        e.printStackTrace();
        return  Result.error();
    }
    @ExceptionHandler(CustomException.class)
    @ResponseBody
    public Result error(CustomException e, HttpServletResponse response){
        e.printStackTrace();
        // 设置 HTTP 状态码
        response.setStatus(Integer.parseInt(e.getCode()));
        return  Result.error(e.getCode(),e.getMsg());
    }
}
