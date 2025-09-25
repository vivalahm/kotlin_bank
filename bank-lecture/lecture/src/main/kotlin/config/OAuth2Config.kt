package org.example.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

/**
 * OAuth2 설정 클래스
 *
 * application.yml 파일의 oauth2 설정을 바인딩하여 관리
 * 여러 OAuth2 제공자(Google, GitHub 등)의 클라이언트 정보를 중앙 집중식으로 관리
 *
 * 설정 파일 예시:
 * ```yaml
 * oauth2:
 *   providers:
 *     google:
 *       client-id: "your-google-client-id"
 *       client-secret: "your-google-client-secret"
 *       redirect-uri: "http://localhost:8080/api/v1/auth/callback"
 *     github:
 *       client-id: "your-github-client-id"
 *       client-secret: "your-github-client-secret"
 *       redirect-uri: "http://localhost:8080/api/v1/auth/callback"
 * ```
 */
@Configuration
@ConfigurationProperties(prefix = "oauth2")
class OAuth2Config {
    /**
     * OAuth2 제공자별 설정 정보 맵
     * 키: 제공자명 (google, github 등)
     * 값: OAuth2ProviderValues 객체
     */
    val providers: MutableMap<String, OAuth2ProviderValues> = mutableMapOf()
}

/**
 * OAuth2 제공자 설정 값 데이터 클래스
 *
 * 각 OAuth2 제공자별로 필요한 클라이언트 인증 정보
 */
data class OAuth2ProviderValues(
    val clientId: String,     // OAuth2 클라이언트 ID
    val clientSecret: String, // OAuth2 클라이언트 시크릿
    val redirectUri: String   // OAuth2 인증 후 리다이렉트될 URI
)