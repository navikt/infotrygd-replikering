package no.nav.historisk.innsyn

import ch.qos.logback.classic.LoggerContext
import ch.qos.logback.classic.sift.MDCBasedDiscriminator
import ch.qos.logback.classic.spi.LoggingEvent
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

class LogbackConfigurationTest {
    @Test
    fun `MDC discriminator avviser filstier og variable referanser`() {
        val context = LoggerContext()
        val discriminator = MDCBasedDiscriminator().apply {
            setContext(context)
            key = "route"
            defaultValue = "safe"
            start()
        }
        try {
            listOf("../outside", "..\\outside", "..", "\${file.separator}outside").forEach { value ->
                val event = LoggingEvent().apply {
                    setMDCPropertyMap(mapOf("route" to value))
                }
                assertThat(discriminator.getDiscriminatingValue(event)).isEqualTo("safe")
            }
            val event = LoggingEvent().apply {
                setMDCPropertyMap(mapOf("route" to "allowed"))
            }
            assertThat(discriminator.getDiscriminatingValue(event)).isEqualTo("allowed")
        } finally {
            discriminator.stop()
            context.stop()
        }
    }

    @Test
    fun `debug for no nav er begrenset til dev og test`() {
        val xml = requireNotNull(javaClass.getResourceAsStream("/logback-spring.xml"))
        val factory = DocumentBuilderFactory.newInstance().apply {
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        }
        val document = xml.use { factory.newDocumentBuilder().parse(it) }
        val loggers = document.getElementsByTagName("logger")
        val navLogger = (0 until loggers.length)
            .map { loggers.item(it) as Element }
            .single { it.getAttribute("name") == "no.nav" }

        assertThat(navLogger.getAttribute("level")).isEqualTo("DEBUG")
        assertThat((navLogger.parentNode as Element).getAttribute("name")).isEqualTo("dev | test")
    }
}
