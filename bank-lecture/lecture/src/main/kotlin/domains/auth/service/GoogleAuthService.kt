package org.example.domains.auth.service

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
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

private const val key = "google" // Google OAuth2 제공자 키

/**
 * Google OAuth2 인증 서비스
 *
 * Google OAuth2 API를 사용하여 사용자 인증을 처리하는 서비스
 * OAuth2 인증 코드로 액세스 토큰을 획득하고, 토큰으로 사용자 정보를 조회
 */
@Service(key)
class GoogleAuthService(
    private val config: OAuth2Config, // OAuth2 설정 정보
    private val httpClient: CallClient // HTTP 클라이언트
) : OAuthServiceInterface {

    private val oAuthInfo = config.providers[key] ?: throw CustomException(ErrorCode.AUTH_CONFIG_NOT_FOUND, key)
    private val tokenURL = "https://oauth2.googleapis.com/token"         // Google 토큰 획득 API
    private val userInfoURL = "https://www.googleapis.com/oauth2/v2/userinfo" // Google 사용자 정보 API

    override val providerName: String = key

    /**
     * OAuth2 인증 코드로 액세스 토큰 획득
     *
     * Google OAuth2 API에 인증 코드를 전송하여 액세스 토큰을 받아옴
     *
     * @param code OAuth2 인증 코드
     * @return Google 액세스 토큰 응답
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

        // JSON 응답을 GoogleTokenResponse 객체로 변환
        val response :GoogleTokenResponse  = JsonUtil.decodeFromJson(jsonString, GoogleTokenResponse.serializer())

        return response
    }

    /**
     * 액세스 토큰으로 Google 사용자 정보 조회
     *
     * Google UserInfo API에 액세스 토큰을 사용하여 사용자 정보를 요청
     *
     * @param accessToken Google 액세스 토큰
     * @return Google 사용자 정보 응답
     */
    override fun getUserInfo(accessToken: String): OAuth2UserResponse {
        val headers = mapOf(
            "Content-Type"  to "application/json",
            "Authorization" to "Bearer $accessToken" // Bearer 토큰으로 인증
        )

        val jsonString = httpClient.GET(userInfoURL, headers)

        // JSON 응답을 GoogleUserResponse 객체로 변환
        val response : GoogleUserResponse = JsonUtil.decodeFromJson(jsonString, GoogleUserResponse.serializer())
        return response
    }
}



/**
 * Google OAuth2 토큰 응답 데이터 클래스
 *
 * Google OAuth2 API에서 반환하는 액세스 토큰 정보
 */
@Serializable
data class GoogleTokenResponse(
    @SerialName("access_token") override val accessToken: String, // Google 액세스 토큰
) : OAuth2TokenResponse

/**
 * Google 사용자 정보 응답 데이터 클래스
 *
 * Google UserInfo API에서 반환하는 사용자 정보
 */
@Serializable
data class GoogleUserResponse(
    override val id: String,    // Google 사용자 ID
    override val email: String, // Google 사용자 이메일
    override val name: String,  // Google 사용자 이름
) : OAuth2UserResponse