package com.jxust.onlinehw.dto;

import java.math.BigDecimal;

/**
 * 批改请求
 */
public class GradeRequest {

    /** 得分 */
    private BigDecimal score;
    /** 评语 */
    private String comment;

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

}
