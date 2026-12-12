import com.xbot.aniliberty.convention.applyPlugin
import com.xbot.aniliberty.convention.configureKotlinMultiplatform
import com.xbot.aniliberty.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project

class KotlinMultiplatformConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            applyPlugin(libs.plugins.kotlin.multiplatform)
            configureKotlinMultiplatform()
        }
    }
}
