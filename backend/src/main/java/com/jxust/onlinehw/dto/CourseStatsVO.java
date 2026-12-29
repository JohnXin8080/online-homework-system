package com.jxust.onlinehw.dto;

import java.math.BigDecimal;

/**
 * 课程统计
 */
public class CourseStatsVO {

    /** 课程 */
    private Long courseId;
    /** 课程名称 */
    private String courseName;
    /** 学生数 */
    private Integer studentCount;
    /** 作业数 */
    private Integer assignmentCount;
    /** 平均分 */
    private BigDecimal avgScore;
    /** 提交率 */
    private BigDecimal submitRate;

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public Integer getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(Integer studentCount) {
        this.studentCount = studentCount;
    }

    public Integer getAssignmentCount() {
        return assignmentCount;
    }

    public void setAssignmentCount(Integer assignmentCount) {
        this.assignmentCount = assignmentCount;
    }

    public BigDecimal getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(BigDecimal avgScore) {
        this.avgScore = avgScore;
    }

    public BigDecimal getSubmitRate() {
        return submitRate;
    }

    public void setSubmitRate(BigDecimal submitRate) {
        this.submitRate = submitRate;
    }

}
