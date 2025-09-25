package org.example.interfaces

/**
 * OAuth2 서비스 인터페이스
 *
 * 다양한 OAuth2 제공자(Google, GitHub 등)에 대한 공통 인터페이스
 * 전략 패턴을 구현하여 제공자별 구현체를 통일된 방식으로 사용
 */
interface OAuthServiceInterface {
    /** OAuth2 제공자 이름 (google, github 등) */
    val providerName: String

    /**
     * 인증 코드로 액세스 토큰 획득
     *
     * @param code OAuth2 인증 코드
     * @return OAuth2 토큰 응답
     */
    fun getToken(code : String) : OAuth2TokenResponse

    /**
     * 액세스 토큰으로 사용자 정보 조회
     *
     * @param accessToken OAuth2 액세스 토큰
     * @return OAuth2 사용자 정보 응답
     */
    fun getUserInfo(accessToken : String) : OAuth2UserResponse
}

/**
 * OAuth2 토큰 응답 인터페이스
 *
 * 모든 OAuth2 제공자의 토큰 응답이 구현해야 하는 공통 인터페이스
 */
interface OAuth2TokenResponse {
    /** OAuth2 액세스 토큰 */
    val accessToken: String
}

/**
 * OAuth2 사용자 정보 응답 인터페이스
 *
 * 모든 OAuth2 제공자의 사용자 정보 응답이 구현해야 하는 공통 인터페이스
 * 제공자마다 다른 응답 구조를 표준화
 */
interface OAuth2UserResponse {
    /** 사용자 고유 식별자 */
    val id : String

    /** 사용자 이메일 (제공자에 따라 null일 수 있음) */
    val email: String?

    /** 사용자 이름 (제공자에 따라 null일 수 있음) */
    val name : String?
}

