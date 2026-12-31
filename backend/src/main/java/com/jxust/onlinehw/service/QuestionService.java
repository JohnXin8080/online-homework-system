package com.jxust.onlinehw.service;

import com.jxust.onlinehw.common.BizException;
import com.jxust.onlinehw.common.PageResult;
import com.jxust.onlinehw.common.UserContext;
import com.jxust.onlinehw.dto.QuestionRequest;
import com.jxust.onlinehw.entity.Question;
import com.jxust.onlinehw.mapper.QuestionMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 题库业务：题目的增删改查与分页检索
 */
@Service
public class QuestionService {

    /** 题目类型白名单：选择 / 判断 / 填空 / 简答 / 程序题 */
    private static final java.util.Set<String> QUESTION_TYPES =
            java.util.Set.of("CHOICE", "TRUE_FALSE", "FILL", "SHORT_ANSWER", "PROGRAM");

    private final QuestionMapper questionMapper;
    private final CourseService courseService;

    public QuestionService(QuestionMapper questionMapper, CourseService courseService) {
        this.questionMapper = questionMapper;
        this.courseService = courseService;
    }

    /**
     * 分页查询题目：教师只能看到自己课程的题，管理员可见全部
     */
    public PageResult<Question> page(Long courseId, String questionType, String keyword, int page, int size) {
        UserContext.requireTeacherOrAdmin();
        Long teacherId = UserContext.isTeacher() ? UserContext.id() : null;
        int safePage = Math.max(page, 1);
        int safeSize = size <= 0 ? 10 : Math.min(size, 100);
        long total = questionMapper.countList(courseId, teacherId, questionType, keyword);
        List<Question> list = questionMapper.selectList(courseId, teacherId, questionType, keyword,
                (safePage - 1) * safeSize, safeSize);
        return PageResult.of(total, list);
    }

    public Question find(Long id) {
        UserContext.requireTeacherOrAdmin();
        Question question = questionMapper.findById(id);
        if (question == null) {
            throw new BizException(404, "题目不存在");
        }
        courseService.requireManageable(question.getCourseId());
        return question;
    }

    public Question create(QuestionRequest request) {
        UserContext.requireTeacherOrAdmin();
        if (request.getCourseId() == null) {
            throw new BizException(400, "请选择所属课程");
        }
        courseService.requireManageable(request.getCourseId());
        if (!StringUtils.hasText(request.getStem())) {
            throw new BizException(400, "题干不能为空");
        }
        Question question = new Question();
        question.setCourseId(request.getCourseId());
        question.setQuestionType(normalizeType(request.getQuestionType()));
        question.setStem(request.getStem().trim());
        question.setOptions(normalizeOptions(question.getQuestionType(), request.getOptions()));
        question.setAnswer(normalizeAnswer(question.getQuestionType(), request.getAnswer()));
        question.setAnalysis(request.getAnalysis());
        question.setScore(normalizeScore(request.getScore()));
        question.setCreatedBy(UserContext.id());
        questionMapper.insert(question);
        return questionMapper.findById(question.getId());
    }

    public Question update(Long id, QuestionRequest request) {
        UserContext.requireTeacherOrAdmin();
        Question exist = questionMapper.findById(id);
        if (exist == null) {
            throw new BizException(404, "题目不存在");
        }
        courseService.requireManageable(exist.getCourseId());
        Long courseId = request.getCourseId() == null ? exist.getCourseId() : request.getCourseId();
        if (!courseId.equals(exist.getCourseId())) {
            courseService.requireManageable(courseId);
        }
        Question patch = new Question();
        patch.setId(id);
        patch.setCourseId(courseId);
        String type = request.getQuestionType() == null ? exist.getQuestionType() : normalizeType(request.getQuestionType());
        patch.setQuestionType(type);
        patch.setStem(StringUtils.hasText(request.getStem()) ? request.getStem().trim() : exist.getStem());
        patch.setOptions(request.getOptions() == null ? exist.getOptions() : normalizeOptions(type, request.getOptions()));
        patch.setAnswer(request.getAnswer() == null ? exist.getAnswer() : normalizeAnswer(type, request.getAnswer()));
        patch.setAnalysis(request.getAnalysis() == null ? exist.getAnalysis() : request.getAnalysis());
        patch.setScore(request.getScore() == null ? exist.getScore() : normalizeScore(request.getScore()));
        questionMapper.update(patch);
        return questionMapper.findById(id);
    }

    public void delete(Long id) {
        UserContext.requireTeacherOrAdmin();
        Question exist = questionMapper.findById(id);
        if (exist == null) {
            throw new BizException(404, "题目不存在");
        }
        courseService.requireManageable(exist.getCourseId());
        questionMapper.deleteById(id);
    }

    private String normalizeType(String type) {
        if (!StringUtils.hasText(type)) {
            throw new BizException(400, "请选择题目类型");
        }
        String value = type.trim().toUpperCase(java.util.Locale.ROOT);
        if (!QUESTION_TYPES.contains(value)) {
            throw new BizException(400, "题目类型不合法，仅支持 CHOICE/TRUE_FALSE/FILL/SHORT_ANSWER/PROGRAM");
        }
        return value;
    }

    private Integer normalizeScore(Integer score) {
        if (score == null || score <= 0) {
            throw new BizException(400, "分值必须为大于 0 的整数");
        }
        if (score > 100) {
            throw new BizException(400, "单题分值不能超过 100");
        }
        return score;
    }

    /** 只有选择题保留选项，其余类型清空 */
    private String normalizeOptions(String type, String options) {
        if (!"CHOICE".equals(type)) {
            return null;
        }
        if (!StringUtils.hasText(options)) {
            throw new BizException(400, "选择题必须填写选项");
        }
        return options.trim();
    }

    /** 客观题必须给参考答案，主观题可留空 */
    private String normalizeAnswer(String type, String answer) {
        boolean objective = "CHOICE".equals(type) || "TRUE_FALSE".equals(type) || "FILL".equals(type);
        if (objective && !StringUtils.hasText(answer)) {
            throw new BizException(400, "选择、判断、填空题必须填写参考答案");
        }
        return StringUtils.hasText(answer) ? answer.trim() : null;
    }
}
