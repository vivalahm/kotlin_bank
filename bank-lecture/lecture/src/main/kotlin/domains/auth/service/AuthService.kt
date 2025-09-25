package org.example.domains.auth.service

import org.example.common.exception.CustomException
import org.example.common.exception.ErrorCode
import org.example.common.jwt.JwtProvider
import org.example.common.logging.Logging
import org.example.common.transaction.Transactional
import org.example.domains.auth.repositry.AuthUserRepository
import org.example.interfaces.OAuthServiceInterface
import org.slf4j.Logger
import org.springframework.stereotype.Service
import com.github.f4b6a3.ulid.UlidCreator
import org.example.types.entity.User

/**
 * 인증 서비스
 * OAuth2 기반 소셜 로그인과 JWT 토큰 관리를 담당하는 핵심 서비스
 *
 * 주요 책임:
 * - OAuth2 콜백 처리 및 사용자 인증
 * - JWT 토큰 생성 및 검증
 * - 사용자 정보 저장 및 관리
 */
@Service
class AuthService(
    private val oAuth2Services: Map<String, OAuthServiceInterface>, // OAuth2 제공자별 서비스 맵 (google, github 등)
    private val jwtProvider: JwtProvider,                           // JWT 토큰 생성/검증 유틸리티
    private val logger : Logger = Logging.getLogger(AuthService::class.java), // 로깅 처리
    private val transaction : Transactional,                        // 트랜잭션 관리
    private val authUserRepository: AuthUserRepository              // 사용자 데이터 저장소
) {

    /**
     * OAuth2 인증 콜백 처리
     *
     * OAuth2 제공자로부터 받은 인증 코드를 처리하여 JWT 토큰을 생성하고 사용자 정보를 저장
     *
     * @param state OAuth2 제공자 식별자 (google, github 등)
     * @param code OAuth2 인증 코드
     * @return 생성된 JWT 토큰
     */
    fun handleAuth(state : String, code : String) : String = Logging.logFor(logger) { log ->
        val provider = state.lowercase() // 제공자명을 소문자로 정규화
        log["provider"] = provider

        // 1. 제공자별 OAuth2 서비스 조회
        val callService = oAuth2Services[provider] ?: throw CustomException(ErrorCode.PROVIDER_NOT_FOUND, provider)

        // 2. 인증 코드로 액세스 토큰 획득
        val accessToken = callService.getToken(code)

        // 3. 액세스 토큰으로 사용자 정보 조회
        val userInfo = callService.getUserInfo(accessToken.accessToken)

        // 4. 사용자 정보를 기반으로 JWT 토큰 생성
        val token = jwtProvider.createToken(provider, userInfo.email, userInfo.name, userInfo.id)

        // 5. 사용자명 결정 (이름 우선, 없으면 이메일 사용)
        val username = (userInfo.name ?: userInfo.email).toString()

        // 6. 사용자 정보 DB 저장/업데이트 (트랜잭션 처리)
        transaction.run {
            val exist = authUserRepository.existsByUsername(username)

            if (exist) {
                // 기존 사용자: JWT 토큰만 업데이트
                authUserRepository.updateAccessTokenByUsername(username, token)
            } else {
                // 신규 사용자: 사용자 정보와 JWT 토큰 저장
                val ulid = UlidCreator.getUlid().toString() // ULID 기반 고유 식별자 생성

                val user = User(ulid, username, token)
                authUserRepository.save(user)
            }
        }

        return@logFor token
    }


    /**
     * JWT 토큰 검증
     *
     * Authorization 헤더에서 Bearer 토큰을 추출하여 유효성을 검증
     *
     * @param authorization Authorization 헤더 값 ("Bearer {token}" 형태)
     * @throws CustomException 토큰이 유효하지 않거나 만료된 경우
     */
    fun verifyToken(authorization : String) {
        // Bearer 접두사 제거 후 토큰 검증
        jwtProvider.verifyToken(authorization.removePrefix("Bearer "))
    }


}