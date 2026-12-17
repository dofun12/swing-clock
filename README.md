<img src="docs/icon/swing-clock.svg" alt="" width="96">

# Swing Clock

[![Release](https://github.com/dofun12/swing-clock/actions/workflows/release.yml/badge.svg)](https://github.com/dofun12/swing-clock/actions/workflows/release.yml)

A desktop clock written in Java Swing, with a fullscreen clock, a countdown timer that stays visible in the taskbar, and a calculator for dates and periods.

![Clock showing the time, weekday and date](docs/screenshots/clock.png)

## Download and run

You need [Java 21](https://docs.aws.amazon.com/corretto/latest/corretto-21-ug/downloads-list.html) or newer.

1. Download [swing-clock.jar](https://github.com/dofun12/swing-clock/releases/latest/download/swing-clock.jar) from the latest release.
2. Run it:

   ```
   java -jar swing-clock.jar
   ```

## Clock

Shows the time, weekday and date as large as the window allows. Press **F11** or double-click the clock for fullscreen.

## Timer

Counts down to a time of day.

![Timer showing the time left until 16:26](docs/screenshots/timer.png)

Click the timer and type the time, for example `1830` for 18:30. It starts after the fourth digit. For a full hour, type `9` or `18` and press **Enter**. If the time has already passed today, the timer counts down to tomorrow.

While a timer is running, the time left is also drawn on an icon in the notification area of the taskbar:

![Tray icons showing 2 hours 37 minutes, 45 minutes, 42 seconds and finished](docs/screenshots/tray-icon.png)

From left to right: hours and minutes, minutes only, seconds only (in orange), and finished. Hover over the icon for the exact time, or click it to open the timer. When the time is up, the app beeps, shows a notification and brings the timer to the front.

> **Windows 11** hides new icons behind the **^** arrow. Drag the icon onto the taskbar to keep it visible.

Closing the window exits the app and stops the timer, so minimize it instead.

## Calculator

Shows the difference between two dates in words, and adds up as many periods as you like.

![Calculator showing a date difference and the total of three periods](docs/screenshots/calculator.png)

- The two dates can be in either order.
- **Add to sum** adds the current period to the list.
- The total uses days as its largest unit, because months and years vary in length.
- Overlapping periods are counted in full each time.

## Settings

Changes how the clock looks. Changes apply immediately and are remembered the next time you open the app.

![Settings with a time pattern, a locale search and a live preview](docs/screenshots/settings.png)

- **Time pattern:** choose a preset or type your own, using the letters of Java's [DateTimeFormatter](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/format/DateTimeFormatter.html#patterns).

  | Pattern | Example |
  |---|---|
  | `HH:mm` | 18:30 |
  | `HH:mm:ss` | 18:30:05 |
  | `hh:mm a` | 06:30 PM |
  | `HH'h'mm` | 18h30 |

- **Locale:** sets the language of the weekday and the wording of the date. Search by name or code, such as `brasil` or `pt-BR`.

## Keyboard shortcuts

| Key | Action |
|---|---|
| **F11** | Turn fullscreen on or off |
| **Esc** | Cancel the time being typed, or leave fullscreen |
| **Enter** | Start the timer with the digits typed so far |
| **Backspace** | Delete the last digit typed |

## Build from source

You need JDK 21 and [Maven](https://maven.apache.org/).

```
git clone https://github.com/dofun12/swing-clock.git
cd swing-clock
mvn package
java -jar target/swing-clock.jar
```

The app has no runtime dependencies. JUnit is used only for the tests.

Every push to `master` is built, tested and published as a new [release](https://github.com/dofun12/swing-clock/releases) by [GitHub Actions](.github/workflows/release.yml).
