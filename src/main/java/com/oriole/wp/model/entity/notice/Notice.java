package com.oriole.wp.model.entity.notice;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
public class Notice implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private String publisher;
    private Long publishDate;

    private String title;
    private String content;

    private Boolean isImportant;
}