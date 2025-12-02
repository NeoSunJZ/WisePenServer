package com.oriole.wp.mapper;

import com.oriole.wp.model.entity.notice.Notice;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface NoticeMapper {
    List<Notice> list();
}
