package org.cyberasap.vibes.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name="verification_attempt")
public class VerificationAttempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String verificationCode;

    @Column(nullable = false)
    private Date verificationCodeCreationDate;

    @Column(nullable = false)
    private Integer attemptsPerCurrentCode;

    private Date lastAttemptDate;

    @Column(nullable = false)
    private Integer codeCreationAttempts;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name="user_info_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private UserInfo user;
}
