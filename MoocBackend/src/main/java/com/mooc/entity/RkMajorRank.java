package com.mooc.entity;

import lombok.Data;

@Data
public class RkMajorRank {

    private Integer id;
    private Integer schoolId;
    private String majorName;
    private String majorLevel;
    private Integer majorRank;
    private Integer rankOrder;
}