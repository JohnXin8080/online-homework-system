import request from './request'

/* ---------- 认证 ---------- */
export const login = (data) => request.post('/auth/login', data)
export const getMe = () => request.get('/auth/me')
export const changePassword = (data) => request.put('/auth/password', data)

/* ---------- 用户 ---------- */
export const pageUsers = (params) => request.get('/users', { params })
export const createUser = (data) => request.post('/users', data)
export const updateUser = (id, data) => request.put(`/users/${id}`, data)
export const deleteUser = (id) => request.delete(`/users/${id}`)
export const resetPassword = (id) => request.put(`/users/${id}/reset-password`)
export const changeUserStatus = (id, status) => request.put(`/users/${id}/status`, null, { params: { status } })
export const listTeachers = () => request.get('/users/teachers')
export const listStudents = (params) => request.get('/users/students', { params })

/* ---------- 专业 / 班级 ---------- */
export const listMajors = (params) => request.get('/majors', { params })
export const saveMajor = (data) => request.post('/majors', data)
export const deleteMajor = (id) => request.delete(`/majors/${id}`)
export const listClasses = (params) => request.get('/classes', { params })
export const saveClass = (data) => request.post('/classes', data)
export const deleteClass = (id) => request.delete(`/classes/${id}`)

/* ---------- 课程 ---------- */
export const pageCourses = (params) => request.get('/courses', { params })
export const getCourse = (id) => request.get(`/courses/${id}`)
export const saveCourse = (data) => (data.id ? request.put(`/courses/${data.id}`, data) : request.post('/courses', data))
export const deleteCourse = (id) => request.delete(`/courses/${id}`)
export const courseStudents = (id) => request.get(`/courses/${id}/students`)
export const courseStats = (id) => request.get(`/courses/${id}/stats`)

/* ---------- 作业 ---------- */
export const pageAssignments = (params) => request.get('/assignments', { params })
export const getAssignment = (id) => request.get(`/assignments/${id}`)
export const createAssignment = (data) => request.post('/assignments', data)
export const updateAssignment = (id, data) => request.put(`/assignments/${id}`, data)
export const deleteAssignment = (id) => request.delete(`/assignments/${id}`)
export const publishAssignment = (id) => request.put(`/assignments/${id}/publish`)
export const closeAssignment = (id) => request.put(`/assignments/${id}/close`)
export const submitAssignment = (id, data) => request.post(`/assignments/${id}/submit`, data)
export const mySubmission = (id) => request.get(`/assignments/${id}/my-submission`)
export const assignmentSubmissions = (id, params) => request.get(`/assignments/${id}/submissions`, { params })
export const assignmentStats = (id) => request.get(`/assignments/${id}/stats`)
export const exportAssignmentUrl = (id) => `/api/assignments/${id}/export`
export const pendingSubmissions = () => request.get('/submissions/pending')
export const mySubmissions = (params) => request.get('/my/submissions', { params })
export const gradeSubmission = (id, data) => request.put(`/submissions/${id}/grade`, data)
export const returnSubmission = (id, data) => request.put(`/submissions/${id}/return`, data)

/* ---------- 题库 ---------- */
export const pageQuestions = (params) => request.get('/questions', { params })
export const getQuestion = (id) => request.get(`/questions/${id}`)
export const createQuestion = (data) => request.post('/questions', data)
export const updateQuestion = (id, data) => request.put(`/questions/${id}`, data)
export const deleteQuestion = (id) => request.delete(`/questions/${id}`)

/* ---------- 公告 ---------- */
export const pageNotices = (params) => request.get('/notices', { params })
export const latestNotices = (limit = 5) => request.get('/notices/latest', { params: { limit } })
export const saveNotice = (data) => request.post('/notices', data)
export const deleteNotice = (id) => request.delete(`/notices/${id}`)

/* ---------- 统计 ---------- */
export const overview = () => request.get('/stats/overview')

export const UPLOAD_URL = '/api/files/upload'
