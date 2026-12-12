import com.xbot.aniliberty.convention.applyPlugin
import com.xbot.aniliberty.convention.configureKotlinJvm
import com.xbot.aniliberty.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project

class KotlinJvmConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            applyPlugin(libs.plugins.kotlin.jvm)
            configureKotlinJvm()
        }
    }
}
