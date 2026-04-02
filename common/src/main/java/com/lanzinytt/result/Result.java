package com.lanzinytt.result;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


/**
 * 统一返回结果
 */
@Data
public class Result<T> implements Serializable {
    @Schema(description = "返回代码")
    private Integer code;
    private String msg;
    private T data;

    public static <T> Result<T> success(){
        Result<T> result = new Result<T>();
        result.code=1;
        return result;
    }
    public static <T> Result<T> success(T object){
        Result<T> result=new Result<T>();
        result.data=object;
        result.code=1;
        return result;
    }
    public static <T> Result<T> error(String msg){
        Result<T> result=new Result<T>();
        result.msg=msg;
        result.code=0;
        return result;
    }
}
