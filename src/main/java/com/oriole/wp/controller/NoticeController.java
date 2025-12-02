package com.oriole.wp.controller;

import com.github.pagehelper.PageInfo;
import com.oriole.wp.model.entity.notice.Notice;
import com.oriole.wp.model.MsgEntity;
import com.oriole.wp.service.NoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/notice/getNotice")
    public MsgEntity<PageInfo<Notice>> getNoticeList(@RequestParam(value = "pageSize", defaultValue = "0") Integer pageSize,
                                                     @RequestParam(value = "pageNum", defaultValue = "0") Integer pageNum) {
        PageInfo<Notice> mapSurfaceList = noticeService.getNoticeList(pageSize, pageNum);
        return new MsgEntity<>("SUCCESS", "1", mapSurfaceList);
    }
}