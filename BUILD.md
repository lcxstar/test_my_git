# Build and acceptance

The branch `snake-android-v1` runs Build Snake APK on pushes using GitHub-hosted Ubuntu. The workflow tests deterministic gameplay, builds a debug APK, verifies its signature and uploads the APK and SHA-256 checksum. Download from the Actions run artifacts; debug signing is intended for testing only.

Manual acceptance: install on Android 6.0 or later; verify the board fits the screen, swipe and buttons work, eating grows the snake, collisions end the game, pause/resume works, backgrounding pauses gameplay, difficulty changes speed and the high score survives app restart. No network permission is requested.
