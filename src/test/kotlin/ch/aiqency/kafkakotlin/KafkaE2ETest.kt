package ch.aiqency.kafkakotlin

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.util.TestPropertyValues
import org.springframework.context.ApplicationContextInitializer
import org.springframework.context.ConfigurableApplicationContext
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.junit4.SpringRunner
import org.testcontainers.containers.KafkaContainer
import org.testcontainers.utility.DockerImageName
import java.util.concurrent.TimeUnit

@RunWith(SpringRunner::class)
@SpringBootTest
@ContextConfiguration(initializers = [KafkaE2ETest.Init::class])
class KafkaE2ETest {

    companion object {
        val bootstrap: String = System.getenv("KAFKA_BOOTSTRAP_SERVERS")
            ?: KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:6.2.1"))
                .also { it.start() }.bootstrapServers
    }

    class Init : ApplicationContextInitializer<ConfigurableApplicationContext> {
        override fun initialize(ctx: ConfigurableApplicationContext) {
            TestPropertyValues.of("kafka.bootstrapAddress=$bootstrap")
                .applyTo(ctx.environment)
        }
    }

    @Autowired lateinit var producer: MKafkaProducer
    @Autowired lateinit var consumer: KMafkaConsumer

    @Test
    fun `app sends and receives through real kafka`() {
        producer.send("hello-e2e")
        val got = consumer.received.poll(10, TimeUnit.SECONDS)
        assertEquals("hello-e2e", got)
    }
}
