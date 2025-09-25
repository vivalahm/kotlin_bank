package org.example.domains.auth.service

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import okhttp3.FormBody
import org.example.common.exception.CustomException
import org.example.common.exception.ErrorCode
import org.example.common.httpClient.CallClient
import org.example.common.json.JsonUtil
import org.example.config.OAuth2Config
import org.example.interfaces.OAuth2TokenResponse
import org.example.interfaces.OAuth2UserResponse
import org.example.interfaces.OAuthServiceInterface
import org.springframework.stereotype.Service

private const val key = "github" // GitHub OAuth2 제공자 키

/**
 * GitHub OAuth2 인증 서비스
 *
 * GitHub OAuth2 API를 사용하여 사용자 인증을 처리하는 서비스
 * OAuth2 인증 코드로 액세스 토큰을 획득하고, 토큰으로 사용자 정보를 조회
 */
@Service(key)
class GithubAuthService(
    private val config: OAuth2Config, // OAuth2 설정 정보
    private val httpClient: CallClient // HTTP 클라이언트
): OAuthServiceInterface {

    private val oAuthInfo = config.providers[key] ?: throw CustomException(ErrorCode.AUTH_CONFIG_NOT_FOUND, key)
    private val tokenURL = "https://github.com/login/oauth/access_token" // GitHub 토큰 획득 API
    private val userInfoURL = "https://api.github.com/user"              // GitHub 사용자 정보 API

    override val providerName: String = key

    /**
     * OAuth2 인증 코드로 액세스 토큰 획득
     *
     * GitHub OAuth2 API에 인증 코드를 전송하여 액세스 토큰을 받아옴
     *
     * @param code OAuth2 인증 코드
     * @return GitHub 액세스 토큰 응답
     */
    override fun getToken(code: String): OAuth2TokenResponse {
        // 토큰 요청을 위한 Form 데이터 생성
        val body = FormBody.Builder()
            .add("code", code)                           // 인증 코드
            .add("client_id", oAuthInfo.clientId)        // 클라이언트 ID
            .add("client_secret", oAuthInfo.clientSecret) // 클라이언트 시크릿
            .add("redirect_uri", oAuthInfo.redirectUri)   // 리다이렉트 URI
            .add("grant_type", "authorization_code")      // 인증 타입 (authorization_code 고정)
            .build()

        val headers = mapOf("Accept" to "application/json")
        val jsonString = httpClient.POST(tokenURL, headers, body)

        // JSON 응답을 GithubTokenResponse 객체로 변환
        val response :GithubTokenResponse  = JsonUtil.decodeFromJson(jsonString, GithubTokenResponse.serializer())

        return response
    }

    /**
     * 액세스 토큰으로 GitHub 사용자 정보 조회
     *
     * GitHub User API에 액세스 토큰을 사용하여 사용자 정보를 요청
     * GitHub API 응답 구조가 다르므로 중간 변환 과정을 거침
     *
     * @param accessToken GitHub 액세스 토큰
     * @return GitHub 사용자 정보 응답
     */
    override fun getUserInfo(accessToken: String): OAuth2UserResponse {
        val headers = mapOf(
            "Content-Type"  to "application/json",
            "Authorization" to "Bearer $accessToken" // Bearer 토큰으로 인증
        )

        val jsonString = httpClient.GET(userInfoURL, headers)

        // GitHub API 응답을 임시 객체로 파싱한 후 표준 형식으로 변환
        val response : GithubUserResponseTemp = JsonUtil.decodeFromJson(jsonString, GithubUserResponseTemp.serializer())
        return response.toOAuth2UserResponse()
    }
}



/**
 * GitHub OAuth2 토큰 응답 데이터 클래스
 *
 * GitHub OAuth2 API에서 반환하는 액세스 토큰 정보
 */
@Serializable
data class GithubTokenResponse(
    @SerialName("access_token") override val accessToken: String, // GitHub 액세스 토큰
    // expires_in - GitHub은 토큰 만료시간을 제공하지 않음
) : OAuth2TokenResponse

/**
 * GitHub 사용자 정보 임시 응답 데이터 클래스
 *
 * GitHub User API의 실제 응답 구조를 나타냄
 * 표준 OAuth2UserResponse와 구조가 달라 변환이 필요
 */
@Serializable
data class GithubUserResponseTemp(
    val id : Int,           // GitHub 사용자 ID (정수형)
    val repos_url : String, // 사용자 저장소 URL (이메일 대신 사용)
    val name: String        // GitHub 사용자 이름
) {
    /**
     * 표준 OAuth2UserResponse 형식으로 변환
     *
     * GitHub API 응답을 공통 OAuth2 응답 형식으로 변환
     * repos_url을 이메일 필드 대신 사용 (GitHub은 이메일을 직접 제공하지 않을 수 있음)
     */
    fun toOAuth2UserResponse() = GithubUserResponse(
        id = id.toString(),   // 정수형 ID를 문자열로 변환
        email = repos_url,    // repos_url을 이메일 필드로 사용
        name = name,
    )
}

/**
 * GitHub 사용자 정보 응답 데이터 클래스
 *
 * 표준 OAuth2UserResponse 인터페이스를 구현한 GitHub 전용 응답 클래스
 */
@Serializable
data class GithubUserResponse(
    override val id : String,     // GitHub 사용자 ID
    override val email : String?, // GitHub 사용자 이메일 (또는 repos_url)
    override val name : String?   // GitHub 사용자 이름
) : OAuth2UserResponse



