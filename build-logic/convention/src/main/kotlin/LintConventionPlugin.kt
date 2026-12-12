import com.xbot.aniliberty.convention.applyPlugin
import com.xbot.aniliberty.convention.configureDetekt
import com.xbot.aniliberty.convention.configureKtlint
import com.xbot.aniliberty.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project

class LintConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            applyPlugin(libs.plugins.detekt)
            configureDetekt()
            configureKtlint()
        }
    }
}
