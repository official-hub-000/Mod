# Experimental MicroHub Hush diagnostic failure

```
[1/8] Downloading pinned Morphe CLI and HushFacebook bundle
[2/8] Fetching pinned HushFacebook desktop decoder source
[3/8] Building the desktop Superpack decoder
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
Calculating task graph as configuration cache cannot be reused due to --write-verification-metadata
> Task :compileJava FAILED

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').
> Could not resolve all files for configuration ':compileClasspath'.
   > Could not resolve com.github.zhkl0228:unidbg-android:0.9.9.
     Required by:
         root project 'superpack-desktop'
      > Repository MavenRepo is disabled due to earlier error below:
         > Could not resolve com.github.zhkl0228:unidbg-dynarmic:0.9.9.
            > Could not get resource 'https://repo.maven.apache.org/maven2/com/github/zhkl0228/unidbg-dynarmic/0.9.9/unidbg-dynarmic-0.9.9.pom'.
               > Could not GET 'https://repo.maven.apache.org/maven2/com/github/zhkl0228/unidbg-dynarmic/0.9.9/unidbg-dynarmic-0.9.9.pom'.
                  > Received status code 429 from server: Too Many Requests
> There is 1 more failure with an identical cause.

* Try:
> Run with --stacktrace option to get the stack trace.
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

BUILD FAILED in 28s
1 actionable task: 1 executed
```
