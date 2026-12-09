# Experimental MicroHub Hush bundle build failure

```
Fetching distribution.
Downloading https://services.gradle.org/distributions/gradle-9.9.2-bin.zip
............10%.............20%.............30%.............40%.............50%.............60%.............70%............80%.............90%.............100%

Welcome to Gradle 9.9.2!

Here are the highlights of this release:
 - Performance improvements for Kotlin DSL compilation
 - Test filtering for non-method JUnit Platform tests
 - Wrapper settings preserved on upgrade
 - Predefined groups in the Problems API

For more details see https://docs.gradle.org/9.9.2/release-notes.html

To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.9.2/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 

FAILURE: Build failed with an exception.

* What went wrong:
Dependency verification failed for configuration 'classpath'
2 artifacts failed verification:
  - guava-parent-33.8.0-jre.pom (com.google.guava:guava-parent:33.8.0-jre) from repository Gradle Central Plugin Repository
  - junit-bom-5.14.4.module (org.junit:junit-bom:5.14.4) from repository Gradle Central Plugin Repository
If the artifacts are trustworthy, you will need to update the gradle/verification-metadata.xml file. For more on how to do this, please refer to https://docs.gradle.org/9.9.2/userguide/dependency_verification.html#sec:troubleshooting-verification in the Gradle documentation.

Open this report for more details: file:///home/runner/work/_temp/hush/build/reports/dependency-verification/at-1796843204783/dependency-verification-report.html

* Try:
> Run with --stacktrace option to get the stack trace.
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

BUILD FAILED in 26s
```
