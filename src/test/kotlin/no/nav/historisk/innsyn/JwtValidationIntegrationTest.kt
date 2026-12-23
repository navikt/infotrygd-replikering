package no.nav.historisk.innsyn

import no.nav.historisk.innsyn.testutil.annotation.IntegrationTest
import no.nav.security.mock.oauth2.MockOAuth2Server
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Import
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestTemplate

@IntegrationTest
@Import(SecurityConfigurationDev::class, JwtValidationIntegrationTest.ProtectedTestController::class)
class JwtValidationIntegrationTest {
    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var mockOAuth2Server: MockOAuth2Server

    @Test
    fun `rejects requests without a token`() {
        val error = assertThrows<HttpClientErrorException> {
            RestTemplate().getForEntity(endpointUrl, String::class.java)
        }

        assertThat(error.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
    }

    @Test
    fun `accepts a valid token`() {
        val token = mockOAuth2Server.issueToken("issuer1", audience = "aud-localhost")
        val headers = HttpHeaders().apply { setBearerAuth(token.serialize()) }
        val response = RestTemplate().exchange(
            endpointUrl,
            HttpMethod.GET,
            HttpEntity<Void>(headers),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isEqualTo("ok")
    }

    @Test
    fun `rejects an invalid token`() {
        val headers = HttpHeaders().apply { setBearerAuth("invalid") }

        val error = assertThrows<HttpClientErrorException> {
            RestTemplate().exchange(
                endpointUrl,
                HttpMethod.GET,
                HttpEntity<Void>(headers),
                String::class.java
            )
        }

        assertThat(error.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
    }

    private val endpointUrl: String
        get() = "http://localhost:$port/test/jwt-protected"

    @RestController
    class ProtectedTestController {
        @GetMapping("/test/jwt-protected")
        fun get() = "ok"
    }
}
