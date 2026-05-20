package stringbootrestapi.coursemanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import stringbootrestapi.coursemanagement.model.dto.respone.CourseResponseV2;
import stringbootrestapi.coursemanagement.model.entity.Course;
import stringbootrestapi.coursemanagement.model.entity.CourseStatus;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    Course findByTitle(String title);

    @Query("SELECT c FROM Course c WHERE c.status = :status")
    Page<Course> findAllByStatus(@Param("status") CourseStatus status, Pageable pageable);

    @Query("""
        SELECT new stringbootrestapi.coursemanagement.model.dto.respone.CourseResponseV2(
            c.id,
            c.title,
            c.status
        )
        FROM Course c
        WHERE c.status = :status
    """)
    Page<CourseResponseV2> findAllByStatusV2(@Param("status") CourseStatus status, Pageable pageable);
}
