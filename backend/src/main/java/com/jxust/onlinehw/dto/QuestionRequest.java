package com.jxust.onlinehw.dto;

/**
 * 题目新增/编辑请求
 */
public class QuestionRequest {

    /** 主键 */
    private Long id;
    /** 所属课程 */
    private Long courseId;
    /** 题目类型：CHOICE / TRUE_FALSE / FILL / SHORT_ANSWER / PROGRAM */
    private String questionType;
    /** 题干 */
    private String stem;
    /** 选项（JSON 数组字符串，仅选择题使用） */
    private String options;
    /** 参考答案 */
    private String answer;
    /** 解析 */
    private String analysis;
    /** 分值 */
    private Integer score;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getQuestionType() {
        return questionType;
    }

    public void setQuestionType(String questionType) {
        this.questionType = questionType;
    }

    public String getStem() {
        return stem;
    }

    public void setStem(String stem) {
        this.stem = stem;
    }

    public String getOptions() {
        return options;
    }

    public void setOptions(String options) {
        this.options = options;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getAnalysis() {
        return analysis;
    }

    public void setAnalysis(String analysis) {
        this.analysis = analysis;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }
}
