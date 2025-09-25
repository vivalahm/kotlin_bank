package org.example.domains.auth.repositry

import org.example.types.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

/**
 * 인증 사용자 저장소
 *
 * 사용자 인증과 관련된 데이터베이스 작업을 담당하는 JPA Repository
 * 사용자 존재 여부 확인과 JWT 토큰 업데이트 기능을 제공
 */
interface AuthUserRepository : JpaRepository<User, String>{

    /**
     * 사용자명 존재 여부 확인
     *
     * 새로운 사용자 가입 시 중복 사용자명 체크를 위해 사용
     *
     * @param username 확인할 사용자명
     * @return 사용자 존재 여부 (true: 존재, false: 미존재)
     */
    fun existsByUsername(username : String) : Boolean

    /**
     * 사용자명으로 JWT 토큰 업데이트
     *
     * 기존 사용자가 재로그인할 때 새로운 JWT 토큰으로 업데이트
     * @Modifying 어노테이션으로 수정 쿼리임을 명시
     *
     * @param username 업데이트할 사용자명
     * @param token 새로운 JWT 토큰
     */
    @Modifying
    @Query("UPDATE User SET accessToken = :accessToken WHERE username = :username")
    fun updateAccessTokenByUsername(
        @Param("username") username: String,
        @Param("accessToken") token: String
    )
}