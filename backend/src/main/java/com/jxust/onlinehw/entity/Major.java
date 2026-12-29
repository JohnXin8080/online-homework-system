package com.jxust.onlinehw.entity;

/**
 * 专业实体
 */
public class Major {

    /** 主键 */
    private Long id;
    /** 所属学院 */
    private String college;
    /** 专业代码 */
    private String majorCode;
    /** 专业名称 */
    private String majorName;
    /** 专业简介 */
    private String description;
    /** 班级数（统计） */
    private Integer classCount;
    /** 学生数（统计） */
    private Integer studentCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public String getMajorCode() {
        return majorCode;
    }

    public void setMajorCode(String majorCode) {
        this.majorCode = majorCode;
    }

    public String getMajorName() {
        return majorName;
    }

    public void setMajorName(String majorName) {
        this.majorName = majorName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getClassCount() {
        return classCount;
    }

    public void setClassCount(Integer classCount) {
        this.classCount = classCount;
    }

    public Integer getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(Integer studentCount) {
        this.studentCount = studentCount;
    }

}
