package com.oriole.wp.service;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.oriole.wp.util.CommonUtils;
import com.oriole.wp.model.dto.UserImportDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class UserExcelListener extends AnalysisEventListener<UserImportDto> {
    public List<UserImportDto> entity = new ArrayList<>();

    @Override
    public void invoke(UserImportDto item, AnalysisContext analysisContext){
        boolean flag = CommonUtils.checkIsNullField(item);
        if (flag){
            return;
        }
        entity.add(item);
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext analysisContext){
        //AppLogger.info("header:" + headMap);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext){
    }

}