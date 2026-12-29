package com.jxust.onlinehw.entity;

/**
 * 课程班级关联实体
 */
public class CourseClass {

    /** 主键 */
    private Long id;
    /** 课程 */
    private Long courseId;
    /** 班级 */
    private Long classId;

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

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

}
