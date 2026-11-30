# Budget Quest Educational App

Budget Quest is an Android education app for **CP3406 Mobile Computing, Assessment 3**. It helps students aged **12–15** practise making a spending plan, responding to an unexpected expense, and checking whether they have enough money left in reserve.

## Features

| Screen | What learners can do |
| --- | --- |
| **Home** | Open either practice activity, Settings, or Progress. |
| **School outing** | Plan an outing with S$50 and a S$10 reserve goal. Decide whether to buy a souvenir, reveal a S$4 transport increase, and compare the original and revised plans. Tap **Finish round** to save the result. |
| **Travel practice** | Convert the price of a museum ticket from euros to Singapore dollars, add meals and transport, and check whether the plan meets the reserve goal. |
| **Settings** | Turn hints on or off for both activities. |
| **Progress** | Review completed school-outing rounds, how many met the reserve goal, and the latest original and revised balances. |

## Getting started

1. Clone or download this repository and open the project root in Android Studio.
2. Install **Android SDK 36** and sync Gradle. The project uses Gradle 8.13 and requests JetBrains Java 21 for the Gradle daemon.
3. Select an emulator or physical device running **Android API 26 or later**, then run the `app` configuration.
4. Choose **Start practice** for the school outing or **Travel practice** for currency conversion.

## Implementation

- **Kotlin, Jetpack Compose, and Material 3** provide the user interface. **Navigation Compose** connects the screens, and both practice activities share a hint setting.
- **ViewModels and repositories** separate screen state, budget calculations, and data access. ViewModel factories supply dependencies.
- **Room** stores completed school-outing rounds so learners can review them after restarting the app.
- **Retrofit and Gson** retrieve the EUR-to-SGD exchange rate from [Frankfurter](https://frankfurter.dev/). The travel screen shows the rate’s source and date. If the request fails, learners can retry or use a clearly labelled example rate.

## Testing

Run these commands from the project root on Windows:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
.\gradlew.bat connectedDebugAndroidTest
```

On macOS or Linux, use `bash gradlew` in place of `.\gradlew.bat`. The instrumented tests require a connected device or emulator.

`OutingPlanTest.kt` defines cases for meeting the reserve exactly, falling short after the transport increase, and restoring the reserve by removing the souvenir. The current instrumented test checks the application context.

Manual checks include saving an outing and reopening Progress after restarting the app, switching hints off and on, and opening Travel practice both online and offline to check the published rate and the labelled example.

## Ethical design and acknowledgements

Budget Quest uses fictional expenses and requires no account. It saves a school-outing result when the learner chooses **Finish round**. Feedback explains the effect of each choice on the reserve using words and numbers. The example exchange rate lets learners continue without a connection and is clearly identified as practice data.

Built from the CP3406 MobileTech Utility App starter for educational use. AI assistance, including feature planning, troubleshooting, code examples, and drafting, is described in the accompanying **Declaration of AI-Generated Material**.
