package stringbootrestapi.coursemanagement.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import stringbootrestapi.coursemanagement.model.dto.request.CourseCreateRequest;
import stringbootrestapi.coursemanagement.model.dto.request.CourseRequest;
import stringbootrestapi.coursemanagement.model.dto.request.CourseUpdateRequest;
import stringbootrestapi.coursemanagement.model.dto.respone.CourseRespone;
import stringbootrestapi.coursemanagement.model.dto.respone.CourseResponseV2;
import stringbootrestapi.coursemanagement.model.dto.respone.InstructorRespone;
import stringbootrestapi.coursemanagement.model.dto.respone.PageResponse;
import stringbootrestapi.coursemanagement.model.entity.Course;
import stringbootrestapi.coursemanagement.model.entity.CourseStatus;
import stringbootrestapi.coursemanagement.model.entity.Instructor;
import stringbootrestapi.coursemanagement.repository.CourseRepository;
import stringbootrestapi.coursemanagement.repository.InstructorRepository;
import stringbootrestapi.coursemanagement.service.CourseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

@Service
public class CourseServiceImpl implements CourseService {
    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;

    @Autowired
    public CourseServiceImpl(CourseRepository courseRepository, InstructorRepository instructorRepository) {
        this.courseRepository = courseRepository;
        this.instructorRepository = instructorRepository;
    }

    @Override
    public List<CourseRespone> getAllCourses() {
        return courseRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    @Override
    public CourseRespone createCourse(CourseCreateRequest request) {
        Course existingCourse = courseRepository.findByTitle(request.getTitle());
        if (existingCourse != null) {
            throw new RuntimeException("Lỗi: Tiêu đề khóa học '" + request.getTitle() + "' đã tồn tại!");
        }

        Instructor instructor = instructorRepository.findById(request.getInstructorId())
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Giảng viên với ID " + request.getInstructorId()));

        Course courseEntity = Course.builder()
                .title(request.getTitle())
                .status(CourseStatus.valueOf(request.getStatus().toUpperCase().trim()))
                .instructorId(instructor)
                .build();

        return mapToResponse(courseRepository.save(courseEntity));
    }

    @Override
    public CourseRespone getCourseById(Long id) {
        Course course = courseRepository.findById(id).orElseThrow(() -> new RuntimeException("Course not found"));
        return mapToResponse(course);
    }

    @Override
    public CourseRespone updateCourse(Long id, CourseUpdateRequest request) {
        Course existingCourse = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy khóa học với ID: " + id));

        Instructor instructor = instructorRepository.findById(request.getInstructorId())
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Giảng viên!"));

        existingCourse.setTitle(request.getTitle());
        existingCourse.setStatus(CourseStatus.valueOf(request.getStatus().toUpperCase().trim()));
        existingCourse.setInstructorId(instructor);

        return mapToResponse(courseRepository.save(existingCourse));
    }

    @Override
    public CourseRespone deleteCourseById(Long id) {
        Course course = courseRepository.findById(id).orElseThrow(() -> new RuntimeException("Course not found"));
        courseRepository.delete(course);
        return mapToResponse(course);
    }

    private CourseRespone mapToResponse(Course course) {
        return CourseRespone.builder()
                .id(course.getId())
                .title(course.getTitle())
                .status(course.getStatus() != null ? course.getStatus().name() : null)
                .instructor(InstructorRespone.builder()
                        .id(course.getInstructorId().getId())
                        .name(course.getInstructorId().getName())
                        .email(course.getInstructorId().getEmail())
                        .build())
                .build();
    }

    @Override
    public PageResponse<CourseRespone> getPagedCourses(int page, int size, String sortBy, Sort.Direction direction) {
        if (page < 0) {
            page = 0;
        }

        String fieldToSort = (sortBy == null || sortBy.trim().isBlank()) ? "id" : sortBy.trim();
        Sort sort = Sort.by(direction, fieldToSort);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Course> coursePage = courseRepository.findAll(pageable);

        Page<CourseRespone> mappedPage = coursePage.map(this::mapToResponse);

        return PageResponse.<CourseRespone>builder()
                .items(mappedPage.getContent())
                .page(mappedPage.getNumber())
                .size(mappedPage.getSize())
                .totalItems(mappedPage.getTotalElements())
                .totalPages(mappedPage.getTotalPages())
                .last(mappedPage.isLast())
                .build();
    }

    @Override
    public PageResponse<CourseResponseV2> getPagedCoursesByStatus(int page, int size, String sortBy, Sort.Direction direction, CourseStatus status) {
        if (page < 0) {
            page = 0;
        }

        String fieldToSort = (sortBy == null || sortBy.trim().isBlank()) ? "id" : sortBy.trim();
        Sort sort = Sort.by(direction, fieldToSort);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<CourseResponseV2> mappedPage = courseRepository.findAllByStatusV2(status, pageable);

        return PageResponse.<CourseResponseV2>builder()
                .items(mappedPage.getContent())
                .page(mappedPage.getNumber())
                .size(mappedPage.getSize())
                .totalItems(mappedPage.getTotalElements())
                .totalPages(mappedPage.getTotalPages())
                .last(mappedPage.isLast())
                .build();
    }
}
