package soia.authezat.infra.asvault.auditor

import org.springframework.context.annotation.Configuration
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class AsvaultWebMvcConfigurer(
    private val asvaultTokenArgumentResolver: AsvaultTokenArgumentResolver,
) :
    WebMvcConfigurer {

    override fun addArgumentResolvers(resolvers: MutableList<HandlerMethodArgumentResolver>) {
        resolvers.add(asvaultTokenArgumentResolver)
        super.addArgumentResolvers(resolvers)
    }

}