# StoryPing — cloud build

This repository is configured to build the installable debug APK using GitHub Actions.

1. Upload all files in this folder to your GitHub repository.
2. Commit them to `main` (or `master`).
3. Open the **Actions** tab.
4. Select **Build StoryPing APK**.
5. Open the successful workflow run.
6. Download the **StoryPing-debug-apk** artifact.
7. Extract it and install `app-debug.apk` on your Samsung S23.

The app uses Android Notification Listener access. It does not require your Instagram password.
