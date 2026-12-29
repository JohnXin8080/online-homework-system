package com.jxust.onlinehw.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 作业统计
 */
public class AssignmentStatsVO {

    /** 作业 */
    private Long assignmentId;
    /** 标题 */
    private String title;
    /** 应交人数 */
    private Integer totalCount;
    /** 已交人数 */
    private Integer submittedCount;
    /** 已批人数 */
    private Integer gradedCount;
    /** 迟交人数 */
    private Integer lateCount;
    /** 平均分 */
    private BigDecimal avgScore;
    /** 最高分 */
    private BigDecimal maxScore;
    /** 最低分 */
    private BigDecimal minScore;
    /** 及格率 */
    private BigDecimal passRate;
    /** 分数分布 */
    private java.util.List<ScoreBucket> distribution;

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Integer getSubmittedCount() {
        return submittedCount;
    }

    public void setSubmittedCount(Integer submittedCount) {
        this.submittedCount = submittedCount;
    }

    public Integer getGradedCount() {
        return gradedCount;
    }

    public void setGradedCount(Integer gradedCount) {
        this.gradedCount = gradedCount;
    }

    public Integer getLateCount() {
        return lateCount;
    }

    public void setLateCount(Integer lateCount) {
        this.lateCount = lateCount;
    }

    public BigDecimal getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(BigDecimal avgScore) {
        this.avgScore = avgScore;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public BigDecimal getMinScore() {
        return minScore;
    }

    public void setMinScore(BigDecimal minScore) {
        this.minScore = minScore;
    }

    public BigDecimal getPassRate() {
        return passRate;
    }

    public void setPassRate(BigDecimal passRate) {
        this.passRate = passRate;
    }

    public java.util.List<ScoreBucket> getDistribution() {
        return distribution;
    }

    public void setDistribution(java.util.List<ScoreBucket> distribution) {
        this.distribution = distribution;
    }

}
