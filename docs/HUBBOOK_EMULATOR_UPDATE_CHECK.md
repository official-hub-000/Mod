# HubBook emulator update check

Only a disposable emulator and throwaway successor key were used. No APK or key was published. No real account or phone was tested.

Run: https://github.com/official-hub-000/Mod/actions/runs/48693031407
Build step outcome: failure
Emulator test outcome: skipped

## Failure tail
```
 - Predefined groups in the Problems API

For more details see https://docs.gradle.org/9.9.2/release-notes.html

To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.9.2/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
Calculating task graph as configuration cache cannot be reused due to --write-verification-metadata
> Task :compileJava
> Task :processResources NO-SOURCE
> Task :classes
> Task :jar
> Task :startScripts
> Task :installDist

BUILD SUCCESSFUL in 20s
4 actionable tasks: 4 executed
Consider enabling configuration cache to speed up this build: https://docs.gradle.org/9.9.2/userguide/configuration_cache_enabling.html
[4/8] Extracting the base APK, Superpack store, metadata, and ARM64 decoder
[5/8] Decoding and verifying every secondary DEX
Unhandled SIGSEGV at rip 0x00007d67b8300222
[main]W/Superpack: Could not get file descriptor from spo file.
OK secondary-1.dex 12677796 72a60ad698b752fbc39648395780ba8e0261acac
OK secondary-2.dex 4172740 d1d3d1d589c9e59c466af9d42eb77a73db1d59f2
OK secondary-3.dex 11319800 4ba70eb3859d42dd0f5a9c68d623e8b15ff68814
OK secondary-4.dex 655524 b5b0223bdb038448ea31556e2154adb077ed4fe4
OK secondary-5.dex 10026120 525b30fa225c4aba43bb013c2e3c2bada8813465
OK secondary-6.dex 11391640 50c69d3b87c6fde61619333a09199d4258d0fc56
OK secondary-7.dex 9963232 2ddb4ddc0e5ef465639960447b0152c1c9aa2823
OK secondary-8.dex 2025176 0f57dd7784ba4f0398dc2f9701bcee73b62e5d82
OK secondary-9.dex 3487280 878e57f5d49ed1aaadf9aa8b4c7cc311f04b3a83
OK secondary-10.dex 8766460 3c543c3e1ba9a75ad0ef90eb7b0a8d5d5edfcb84
OK secondary-11.dex 6414596 8968e93f3a0b5441df4d7bd8782e74796e13576a
OK secondary-12.dex 9428028 62d151e46dd58721521766ee2e197647336d0450
OK secondary-13.dex 4931352 d4a67449f5ef6c7e027007ebc552679129645124
OK secondary-14.dex 9315268 689da632bf9b286b29674c0e4a9faa07562d0fec
OK secondary-15.dex 6307404 2521d73d77200ab00513c080c6912b13a04ebd70
OK secondary-16.dex 8735104 aab4e44599b379d281bcfea431e8f08ff9234ee2
OK secondary-17.dex 9876136 06fc78bfef27d1c387ef09749cc7c361c7372966
OK secondary-18.dex 9944900 19c46885beaecb16ada19d2f179792d221a8f9c0
OK secondary-19.dex 6934924 555f80795a5fa3a45a00ccb0b2a14ec824a4b4d8
OK secondary-20.dex 7353824 9071d3771a1484ca81b2300ae1e3856bf5313d9f
OK secondary-21.dex 9320472 93e6f0a5e32d763190e6dea4376349a5176415e8
OK secondary-22.dex 8490080 c7848a363495cb26cbe18d813587209942fe59f1
OK secondary-23.dex 8928348 0db4cfbbbcd87881d9071c86280da44250b08c8d
OK secondary-24.dex 9164748 4e8c8876d61395fd7372f4a684d35c00920bb6e6
OK secondary-25.dex 251028 a79bbbb539fe017d29a141a11d55a3d7bdb7e7b0
VERIFIED 25 ok, 0 bad, 23383 ms
[storeless] base.apk: 25 DEX files from store-0.dex.spo (38307055 bytes) now classes2.dex to classes26.dex -> facebook-storeless.apkm, 133881065 bytes
[6/8] Selecting all HushFacebook modules
Required glass or selected feature hooks missing from selected patches
```
