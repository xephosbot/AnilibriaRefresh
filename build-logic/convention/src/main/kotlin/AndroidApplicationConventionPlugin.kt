import com.xbot.aniliberty.convention.applyPlugin
import com.xbot.aniliberty.convention.configureAndroidApplication
import com.xbot.aniliberty.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            applyPlugin(libs.plugins.android.application)
            configureAndroidApplication()
        }
    }
}
