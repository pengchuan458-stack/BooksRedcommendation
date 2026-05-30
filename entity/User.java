package springdemo1.lessiondesign.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String password;

    // 0=读者 1=管理员
    @Column(nullable = false)
    private Integer role = 0;

    @Column(name = "real_name", length = 50)
    private String realName;

    @Column(name = "student_id", length = 20)
    private String studentId;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}