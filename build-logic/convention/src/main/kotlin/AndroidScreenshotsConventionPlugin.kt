/*
 * Convention plugin for screenshot tests of the Compose previews
 * Configures: Roborazzi generates one Robolectric test per @Preview in the module's own package;
 *             the golden images live in src/test/screenshots and verifyRoborazziDebug compares against them
 * Applies to: library modules with previews (feature/:feature-name)
 */

import com.android.build.api.dsl.LibraryExtension
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidScreenshotsConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "io.github.takahirom.roborazzi")

            // Robolectric renders the real strings, fonts and drawables, so the resources must be on the test classpath.
            extensions.configure<LibraryExtension> {
                testOptions.unitTests.isIncludeAndroidResources = true
            }

            extensions.configure<RoborazziExtension> {
                outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))
                generateComposePreviewRobolectricTests {
                    enable.set(true)
                    // Only this module's previews: the scanner walks the whole test classpath otherwise.
                    packages.set(provider { listOf(extensions.getByType(LibraryExtension::class.java).namespace!!) })
                    // Every preview in the app is a private function.
                    includePrivatePreviews.set(true)
                    robolectricConfig.set(
                        mapOf(
                            "sdk" to "[36]",
                            // The 360 dp phone the reviews name: a Greek label that wraps shows here first.
                            "qualifiers" to "RobolectricDeviceQualifiers.SmallPhone",
                        )
                    )
                }
            }

            // The same clock zone on every machine, so a time in a preview renders the same here and on GitHub.
            tasks.withType(org.gradle.api.tasks.testing.Test::class.java).configureEach {
                systemProperty("user.timezone", "UTC")
            }

            dependencies {
                add("testImplementation", libs.findLibrary("roborazzi.compose.preview.scanner.support").get())
                add("testImplementation", libs.findLibrary("composable.preview.scanner").get())
                add("testImplementation", libs.findLibrary("robolectric").get())
                add("testImplementation", libs.findLibrary("androidx.compose.ui.test.junit4").get())
                add("testImplementation", libs.findLibrary("junit").get())
            }
        }
    }
}
