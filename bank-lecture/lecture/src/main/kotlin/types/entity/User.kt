package org.example.types.entity

import jakarta.persistence.*;
import java.time.LocalDateTime

/**
 * 사용자 엔티티
 *
 * OAuth2 소셜 로그인을 통해 가입한 사용자 정보를 저장하는 JPA 엔티티
 * ULID를 기본키로 사용하여 분산 환경에서의 고유성을 보장
 */
@Entity
@Table(name = "user")
data class User (
    /**
     * 사용자 고유 식별자 (ULID)
     * ULID(Universally Unique Lexicographically Sortable Identifier) 사용으로
     * 분산 환경에서의 고유성과 시간순 정렬 보장
     */
    @Id
    @Column(name = "ulid", length = 26)
    val ulid: String,

    /**
     * 사용자명
     * OAuth2 제공자에서 받은 이름 또는 이메일을 기반으로 설정
     * 시스템 내에서 고유해야 함
     */
    @Column(name = "username", nullable = false, unique = true, length = 50)
    val username: String,

    /**
     * JWT 액세스 토큰
     * 사용자 인증을 위한 JWT 토큰을 저장
     * 로그인 시마다 갱신됨
     */
    @Column(name = "access_token", length = 255)
    val accessToken: String? = null,

    /**
     * 계정 생성 시간
     * 사용자가 최초 가입한 시간을 기록
     * 수정 불가능하도록 설정
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    /**
     * 사용자 소유 은행 계좌 목록
     * 사용자와 계좌는 일대다 관계
     * 지연 로딩으로 성능 최적화
     */
    @OneToMany(mappedBy = "user")
    val accounts: List<Account> = mutableListOf()
)