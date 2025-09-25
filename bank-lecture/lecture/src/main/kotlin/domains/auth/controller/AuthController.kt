package org.example.domains.auth.controller

import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletResponse
import org.example.domains.auth.service.AuthService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.net.URI

/**
 * 인증 컨트롤러
 *
 * OAuth2 기반 소셜 로그인 API 엔드포인트를 제공
 * 콜백 처리와 토큰 검증 기능을 담당
 */
@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authService: AuthService // 인증 서비스
) {

    /**
     * OAuth2 콜백 엔드포인트
     *
     * OAuth2 제공자로부터 받은 인증 코드를 처리하여 JWT 토큰을 생성하고
     * HttpOnly 쿠키로 설정한 후 프론트엔드로 리다이렉트
     *
     * @param code OAuth2 인증 코드
     * @param state OAuth2 제공자 식별자 (google, github 등)
     * @param response HTTP 응답 객체 (쿠키 설정을 위함)
     * @return 프론트엔드로의 리다이렉트 응답
     */
    @GetMapping("/callback")
    fun callback(
        @RequestParam("code", required = true) code : String,  // 인증 코드
        @RequestParam("state", required = true) state : String, // 제공자 식별자
        response: HttpServletResponse
    ) : ResponseEntity<Map<String, String>> {
        // 1. 인증 처리 및 JWT 토큰 생성
        val token : String = authService.handleAuth(state, code)

        // 2. JWT 토큰을 HttpOnly 쿠키로 설정 (XSS 보안 강화)
        response.addCookie(
            Cookie("authToken", token).apply {
                isHttpOnly = true      // JavaScript 접근 차단 (XSS 방지)
                path = "/"             // 모든 경로에서 사용 가능
                maxAge = 60 * 60 * 24  // 24시간 유효
            }
        )

        // 3. 프론트엔드로 리다이렉트
        // TODO: 리다이렉트 URL을 설정 파일로 관리
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create("http://localhost:3000")).build()
    }


    /**
     * JWT 토큰 검증 엔드포인트
     *
     * 클라이언트가 전송한 JWT 토큰의 유효성을 검증
     * 토큰이 유효하지 않거나 만료된 경우 예외 발생
     *
     * @param authHeader Authorization 헤더 ("Bearer {token}" 형태)
     * @throws CustomException 토큰이 유효하지 않거나 만료된 경우
     */
    @GetMapping("/verify-token")
    fun verifyToken(
        @RequestHeader("Authorization", required = true) authHeader: String, // Authorization 헤더
    ) {
        // JWT 토큰 유효성 검증
        authService.verifyToken(authHeader)
    }
}