package com.lanzinytt.context;

/**
 * 本地Thread缓存账号ID和角色
 */
public class BaseContext {
    
    private static ThreadLocal<Long> threadLocal=new ThreadLocal<>();
    
    private static ThreadLocal<Integer> roleLocal=new ThreadLocal<>();
    
    public static void setCurrentId(Long id){
        threadLocal.set(id);
    }
    
    public static Long getCurrentId(){
        return threadLocal.get();
    }
    
    public static void removeCurrentId(){
        threadLocal.remove();
    }

    public static void setCurrentRole(Integer role){
        roleLocal.set(role);
    }

    public static Integer getCurrentRole(){
        return roleLocal.get();
    }

    public static void removeCurrentRole(){
        roleLocal.remove();
    }
}
