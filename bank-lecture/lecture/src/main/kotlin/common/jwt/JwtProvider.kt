package org.example.common.jwt

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.AlgorithmMismatchException
import com.auth0.jwt.exceptions.TokenExpiredException
import com.auth0.jwt.interfaces.DecodedJWT
import org.example.common.exception.CustomException
import org.example.common.exception.ErrorCode
import java.io.InvalidClassException
import java.security.SignatureException
import java.util.Date

/**
 * JWT 토큰 제공자
 *
 * JWT 토큰의 생성과 검증을 담당하는 유틸리티 클래스
 * HMAC256 알고리즘을 사용하여 토큰 서명 및 검증을 수행
 */
@Component
class JwtProvider(
    @Value("\${jwt.secret-key}") private val secretKey: String, // JWT 서명을 위한 비밀키
    @Value("\${jwt.time}") private val time : Long             // 토큰 만료 시간 (분 단위)
) {

    private val ONE_MINUTE_TO_MILLIS : Long = 60 * 1000 // 1분을 밀리초로 변환하는 상수

    /**
     * JWT 토큰 생성
     *
     * 사용자 정보를 포함한 JWT 토큰을 생성
     * Subject에 플랫폼, 이메일, 이름, ID를 포함하여 사용자 식별 정보 저장
     *
     * @param platform OAuth2 제공자 (google, github 등)
     * @param email 사용자 이메일
     * @param name 사용자 이름
     * @param id 사용자 ID (플랫폼별 고유 식별자)
     * @return 생성된 JWT 토큰 문자열
     */
    fun createToken(platform : String, email : String?, name : String?, id: String) : String {
        return JWT.create()
            .withSubject("$platform - $email - $name - $id") // 사용자 식별 정보를 Subject에 저장
            .withIssuedAt(Date())                             // 토큰 발급 시간
            .withExpiresAt(Date(System.currentTimeMillis() + time * ONE_MINUTE_TO_MILLIS)) // 토큰 만료 시간
            .sign(Algorithm.HMAC256(secretKey))               // HMAC256 알고리즘으로 서명
    }

    /**
     * JWT 토큰 검증
     *
     * JWT 토큰의 서명과 만료 시간을 검증하고 디코딩된 토큰 정보를 반환
     * 검증 실패 시 적절한 커스텀 예외를 발생시킴
     *
     * @param token 검증할 JWT 토큰 문자열
     * @return 디코딩된 JWT 정보
     * @throws CustomException 토큰이 유효하지 않거나 만료된 경우
     */
    fun verifyToken(token : String) : DecodedJWT {
        try {
            // HMAC256 알고리즘으로 토큰 검증 및 디코딩
            return JWT.require(Algorithm.HMAC256(secretKey)).build().verify(token)
        } catch (e: AlgorithmMismatchException) {
            // 알고리즘 불일치 예외
            throw CustomException(ErrorCode.TOKEN_IS_INVALID, e.message)
        } catch (e : SignatureException) {
            // 서명 검증 실패 예외
            throw CustomException(ErrorCode.TOKEN_IS_INVALID, e.message)
        } catch (e : InvalidClassException) {
            // 잘못된 토큰 형식 예외
            throw CustomException(ErrorCode.TOKEN_IS_INVALID, e.message)
        } catch (e: TokenExpiredException) {
            // 토큰 만료 예외
            throw CustomException(ErrorCode.TOKEN_IS_EXPIRED, e.message)
        }
    }


}