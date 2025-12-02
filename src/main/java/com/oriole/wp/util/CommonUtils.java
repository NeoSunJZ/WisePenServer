package com.oriole.wp.util;

import com.alibaba.excel.annotation.ExcelProperty;
import com.oriole.wp.model.entity.user.UserInfo;
import com.oriole.wp.model.CommonConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.util.Objects;

@Slf4j
public class CommonUtils {

    public static boolean checkUserByGroup(UserInfo userInfo, Integer groupId){
        if (groupId == null){
            return false;
        }else return CommonConstants.USER_ROLE_TEACHER.equals(userInfo.getRole()) ||
                (CommonConstants.USER_ROLE_STUDENT.equals(userInfo.getRole()));
    }

    public static boolean checkIsNullField(Object type){
        boolean exist = true;
        String[] fieldName = getFieldName(type);
        for(String string : fieldName){
            Object fieldValue = getFieldValue(type, string);
            if(fieldValue instanceof String){
                if(!StringUtils.isEmpty(fieldValue)){
                    exist = false;
                }
            }
            if(!Objects.isNull(fieldValue)){
                exist = false;
            }
        }
        return exist;
    }

    /**
     * 获取属性名数组
     * */
    public static String[] getFieldName(Object o){
        Field[] fields=o.getClass().getDeclaredFields();
        String[] fieldNames=new String[fields.length];
        for(int i=0; i<fields.length; i++){
            if(fields[i].isAnnotationPresent(ExcelProperty.class)){
                fieldNames[i]=fields[i].getName();
            }
        }
        return fieldNames;
    }

    public static Object getFieldValue(Object o,String name){
        try {
            Field[] fields = o.getClass().getDeclaredFields();
            Object object = null;
            for (Field field : fields) {
                // 可以获取到私有属性
                field.setAccessible(true);
                if (field.getName().toUpperCase().equals(name.toUpperCase())) {
                    object = field.get(o);
                    break;
                }
            }
            return object;
        }catch (Exception e) {
            log.error("获取值异常,field={}"+o, e);
            return false;
        }
    }
}
