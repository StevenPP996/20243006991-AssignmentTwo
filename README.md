# Whack-a-Mole

COMPX202/Y05853 Assignment Two · 20243006991

An Android game written in Java with XML layouts. Tap the mole when it appears in the 3×3 grid. A successful tap earns one point and immediately hides the mole. Each round lasts 30 seconds.

## Run the app

Open this folder in Android Studio and sync the Gradle project. With Android SDK Platform 37 installed, run the `app` configuration on a device or emulator running Android 6.0 (API 23) or later. A Pixel 6 emulator matches the assignment's reference device.

To build and run Android lint from the terminal on Windows:

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug
```

On macOS or Linux, replace `.\gradlew.bat` with `./gradlew`. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Play and view scores

- Select **Play Game** to start a round. Empty holes and repeat taps on a mole that has already been hit do not score.
- When the timer ends, enter a player name, select one of six avatar colours and press **Submit**.
- Open **Leaderboard** from the main menu to see the five highest scores. Tied scores keep their submission order. Scores are saved on the device.
- From the game, player form or leaderboard, the system Back button returns to the main menu. Leaving a round or form this way discards the unsubmitted score.

## Implementation

- `MainActivity`, `GameActivity`, `PlayerActivity` and `LeaderboardActivity` implement the screen transitions in the supplied UML state diagram.
- `GameLogic` uses a main-thread `Handler` for the mole and a `CountDownTimer` for the round. The round's deadline and score survive activity recreation.
- `Mole` manages a hole's image and visibility. `Player` stores a name, avatar colour and score. The `Leaderboard` singleton ranks entries and saves the top five in `SharedPreferences`.

Artwork comes from the assignment's supplied Resources archive.
