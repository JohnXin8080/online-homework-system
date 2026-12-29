package com.jxust.onlinehw.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 课程编辑请求
 */
public class CourseRequest {

    /** 主键 */
    private Long id;
    /** 课程编号 */
    private String courseCode;
    /** 课程名称 */
    private String courseName;
    /** 学分 */
    private BigDecimal credit;
    /** 学时 */
    private Integer hours;
    /** 学期 */
    private String term;
    /** 教师 */
    private Long teacherId;
    /** 简介 */
    private String intro;
    /** 授课班级 */
    private java.util.List<Long> classIds;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public BigDecimal getCredit() {
        return credit;
    }

    public void setCredit(BigDecimal credit) {
        this.credit = credit;
    }

    public Integer getHours() {
        return hours;
    }

    public void setHours(Integer hours) {
        this.hours = hours;
    }

    public String getTerm() {
        return term;
    }

    public void setTerm(String term) {
        this.term = term;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }

    public java.util.List<Long> getClassIds() {
        return classIds;
    }

    public void setClassIds(java.util.List<Long> classIds) {
        this.classIds = classIds;
    }

}
