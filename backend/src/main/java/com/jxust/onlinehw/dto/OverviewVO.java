package com.jxust.onlinehw.dto;

import java.math.BigDecimal;

/**
 * 首页概览
 */
public class OverviewVO {

    /** 用户总数 */
    private Integer userTotal;
    /** 学生数 */
    private Integer studentTotal;
    /** 教师数 */
    private Integer teacherTotal;
    /** 课程数 */
    private Integer courseTotal;
    /** 作业数 */
    private Integer assignmentTotal;
    /** 提交数 */
    private Integer submissionTotal;
    /** 待批改数 */
    private Integer pendingGrade;
    /** 平均分 */
    private BigDecimal avgScore;
    /** 提交率 */
    private BigDecimal submitRate;

    public Integer getUserTotal() {
        return userTotal;
    }

    public void setUserTotal(Integer userTotal) {
        this.userTotal = userTotal;
    }

    public Integer getStudentTotal() {
        return studentTotal;
    }

    public void setStudentTotal(Integer studentTotal) {
        this.studentTotal = studentTotal;
    }

    public Integer getTeacherTotal() {
        return teacherTotal;
    }

    public void setTeacherTotal(Integer teacherTotal) {
        this.teacherTotal = teacherTotal;
    }

    public Integer getCourseTotal() {
        return courseTotal;
    }

    public void setCourseTotal(Integer courseTotal) {
        this.courseTotal = courseTotal;
    }

    public Integer getAssignmentTotal() {
        return assignmentTotal;
    }

    public void setAssignmentTotal(Integer assignmentTotal) {
        this.assignmentTotal = assignmentTotal;
    }

    public Integer getSubmissionTotal() {
        return submissionTotal;
    }

    public void setSubmissionTotal(Integer submissionTotal) {
        this.submissionTotal = submissionTotal;
    }

    public Integer getPendingGrade() {
        return pendingGrade;
    }

    public void setPendingGrade(Integer pendingGrade) {
        this.pendingGrade = pendingGrade;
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
