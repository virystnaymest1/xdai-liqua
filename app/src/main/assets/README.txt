APKForge GitHub Actions workflow fix

1. Extract this ZIP in the repository root, preserving the .github folder.
2. It contains .github/workflows/apkforge-release.yml.
3. Commit and push the file, then run it from GitHub Actions.

Important:
- This ZIP contains the workflow configuration only, not your Android source code.
- The workflow searches the repository for gradlew, so the Gradle project can be in a subfolder.
- Android platform packages are set to android-36 and android-35. If your project uses a different compileSdk, adjust the platforms accordingly.
- A new release keystore is generated on every run. Do not use this for Play Store updates that require a stable signing identity.
