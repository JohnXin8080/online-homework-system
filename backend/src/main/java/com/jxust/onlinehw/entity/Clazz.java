package com.jxust.onlinehw.entity;

/**
 * 班级实体
 */
public class Clazz {

    /** 主键 */
    private Long id;
    /** 班级名称 */
    private String className;
    /** 年级 */
    private String grade;
    /** 专业 */
    private Long majorId;
    /** 班主任 */
    private Long headTeacherId;
    /** 专业名称（关联查询） */
    private String majorName;
    /** 班主任姓名（关联查询） */
    private String headTeacherName;
    /** 学生数（统计） */
    private Integer studentCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public Long getMajorId() {
        return majorId;
    }

    public void setMajorId(Long majorId) {
        this.majorId = majorId;
    }

    public Long getHeadTeacherId() {
        return headTeacherId;
    }

    public void setHeadTeacherId(Long headTeacherId) {
        this.headTeacherId = headTeacherId;
    }

    public String getMajorName() {
        return majorName;
    }

    public void setMajorName(String majorName) {
        this.majorName = majorName;
    }

    public String getHeadTeacherName() {
        return headTeacherName;
    }

    public void setHeadTeacherName(String headTeacherName) {
        this.headTeacherName = headTeacherName;
    }

    public Integer getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(Integer studentCount) {
        this.studentCount = studentCount;
    }

}
