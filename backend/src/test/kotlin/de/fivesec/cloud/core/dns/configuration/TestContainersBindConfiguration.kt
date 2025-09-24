package de.fivesec.cloud.core.dns.configuration

import com.github.dockerjava.api.model.ExposedPort
import com.github.dockerjava.api.model.PortBinding
import com.github.dockerjava.api.model.Ports
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.core.io.support.PathMatchingResourcePatternResolver
import org.testcontainers.containers.GenericContainer
import org.testcontainers.utility.DockerImageName
import org.testcontainers.utility.MountableFile

@TestConfiguration
class TestContainersBindConfiguration {


    companion object {
        val bindContainer: GenericContainer<*> = GenericContainer(
            DockerImageName.parse("ubuntu/bind9:latest")
        ).apply {
            withCopyFileToContainer(
                MountableFile.forClasspathResource("bind/named.conf"),
                "/etc/bind/named.conf"
            )
            withCopyFileToContainer(
                MountableFile.forClasspathResource("bind/named.conf.local"),
                "/etc/bind/named.conf.local"
            )
            withCopyFileToContainer(
                MountableFile.forClasspathResource("bind/named.conf.options"),
                "/etc/bind/named.conf.options"
            )
            withCopyFileToContainer(
                MountableFile.forClasspathResource("bind/ddns.key"),
                "/etc/bind/keys/ddns.key"
            )

            val resolver = PathMatchingResourcePatternResolver()
            val resources = resolver.getResources("classpath:bind/zones/*")

            resources.forEach { resource ->
                val filename = resource.filename
                if (filename != null) {
                    withCopyFileToContainer(
                        MountableFile.forClasspathResource("bind/zones/$filename", 511),
                        "/var/lib/bind/zones/$filename"
                    )
                }
            }

            withLogConsumer { frame ->
                println("BIND> ${frame.utf8String.trim()}")
            }
                .withCreateContainerCmdModifier { cmd ->
                    cmd.withHostConfig(
                        cmd.hostConfig!!.withPortBindings(
                            PortBinding(Ports.Binding.bindPort(15553), ExposedPort.tcp(53)),
                            PortBinding(Ports.Binding.bindPort(15553), ExposedPort.udp(53))
                        )
                    )
                }
            withCommand("sh", "-c", "chmod -R 777 /var/lib/bind/zones && named -c /etc/bind/named.conf -g -u bind")
            withReuse(true)
            start()
        }
    }

    @Bean
    fun dnsHost(): String = bindContainer.host

    @Bean
    fun dnsPort(): Int = bindContainer.getMappedPort(53)
}