package com.mooc.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RkSchool {

    private Integer id;
    private String schoolRank;
    private String schoolCn;
    private String schoolEn;
    private String tags;
    private String schoolType;
    private String schoolCity;
    private String schoolPhoneNumber;
    private String schoolEmail;
    private String details;
    private String officialWebsite;
    private String schoolLogoURL;
    private BigDecimal teacherInputScore;
    private BigDecimal studyAtmosphereScore;
    private BigDecimal facilitiesScore;
    private BigDecimal scholarshipScore;
    private BigDecimal campusLifeScore;
    private BigDecimal employmentScore;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String logoImages;
}