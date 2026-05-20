package stringbootrestapi.coursemanagement.model.dto.respone;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class CourseRespone {
    private Long id;
    private String title;
    private String status;
    private InstructorRespone instructor;
}
