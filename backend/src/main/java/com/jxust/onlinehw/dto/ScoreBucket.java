package com.jxust.onlinehw.dto;

/**
 * 分数段
 */
public class ScoreBucket {

    /** 分数段 */
    private String range;
    /** 人数 */
    private Integer count;

    public String getRange() {
        return range;
    }

    public void setRange(String range) {
        this.range = range;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

}
