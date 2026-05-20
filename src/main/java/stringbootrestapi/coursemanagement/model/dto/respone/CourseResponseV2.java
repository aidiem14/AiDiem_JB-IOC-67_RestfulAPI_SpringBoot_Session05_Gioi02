package stringbootrestapi.coursemanagement.model.dto.respone;

import lombok.*;
import stringbootrestapi.coursemanagement.model.entity.CourseStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponseV2 {
    private Long id;
    private String title;
    private CourseStatus status;
}
