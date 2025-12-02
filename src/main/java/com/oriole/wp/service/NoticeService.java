package com.oriole.wp.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oriole.wp.model.entity.notice.Notice;
import com.oriole.wp.mapper.NoticeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


@Service
@Slf4j
public class NoticeService {

    @Resource
    NoticeMapper noticeMapper;

    public PageInfo<Notice> getNoticeList(Integer pageSize, Integer pageNum) {
        PageHelper.startPage(pageNum, pageSize, true);
        List<Notice> noticeList = noticeMapper.list();
        return new PageInfo<>(noticeList);
    }
}
