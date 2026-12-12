# Firebase scaffold (disabled)

There is intentionally no Firebase SDK dependency, Google Services Gradle plugin, or `google-services.json` in this project. This keeps the game compile-safe, private, and fully offline by default. To opt in, use the current official Firebase Android setup guide and credentials from the Firebase Console; follow the main project README's security and privacy checklist. Never put a production `google-services.json` into a public repository or a distributable project ZIP.
