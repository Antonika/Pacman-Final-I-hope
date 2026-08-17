# Pacman #12682 — Simplified Robot Code Guide

This explains, in plain English, what changed and what every remaining file
does. Read this top to bottom once and you'll understand the whole project.

## The short version

The old code had **3 different frameworks doing the same job**:
1. A full copy of **WPILib** (FRC's framework) pasted into `edu/wpi/first/...`
2. A full copy of **FTCLib** pasted into `lib/ftclib/...`
3. The *real* FTCLib library, downloaded from the internet, used in one file

That's why it felt complicated — every subsystem was wrapped in
`SubsystemBase`, every action was wrapped in a `Command`, and there was a
`CommandScheduler` running the whole show. None of that is required for FTC.
It's a pattern borrowed from FRC (a different, harder robotics program).

**What we did:** ripped all three out, and rewrote every subsystem as a
plain Java class with plain methods, driven by one plain `while` loop in
`TeleOp.java`. Same robot, same motors, same tuned PID numbers — just no
extra machinery underneath.

We also removed, per what you told us:
- Autonomous (all of it — can add back later, see bottom of this doc)
- The Limelight vision subsystem (`Vision.java`) — it wasn't wired to any
  buttons anyway, totally dead code
- `VertPusher.java` — this is a bonus: it turned out to be a **duplicate**
  of the pusher servos `IntakeIndexer` already controlled. Same 3 servo
  names, same positions, just never used. Dead code.
- `Diffy.java` (the turret/hood aiming mechanism) — per "don't need the
  turret to rotate"
- ~90 unused stock sample files FTC's SDK ships by default in
  `FtcRobotController` (BasicOpMode, ConceptAprilTag, SensorColor, etc.) —
  none of these were your code, just unused reference examples

**Files went from 47 (team code + vendored libraries) down to 8.**

---

## Folder map

```
TeamCode/src/main/java/org/firstinspires/ftc/teamcode/
├── opmodes/
│   └── TeleOp.java              ← START HERE. The one program that runs in a match.
├── subsystems/
│   ├── drive/
│   │   ├── Constants.java       ← wiring + tuning numbers for the drivetrain
│   │   ├── Drive.java           ← controls the wheels
│   │   └── Tuning.java          ← official Pedro Pathing tuning menu (untouched)
│   ├── shooter/
│   │   ├── Shooter.java         ← controls the flywheel motors
│   │   └── ShooterConstants.java← tunable numbers for the flywheel
│   └── indexer/
│       └── IntakeIndexer.java   ← controls intake, belt, and 3 pusher servos
└── util/
    └── KTelemetry.java          ← sends debug text to Driver Station + Panels
```

That's it. Every mechanism on the robot = one file. No other files needed.

---

## File-by-file, explained like you're new to this

### `opmodes/TeleOp.java` — the entry point
This is what actually runs when you press ▶️ on the Driver Station during a
match. It does two things, in order:
1. **Once, at start:** builds one of each subsystem (`Drive`, `Shooter`,
   `IntakeIndexer`) — this is where they connect to your actual motors.
2. **Forever, in a loop, until the match ends:** reads what buttons are
   pressed on gamepad1, and calls a method on a subsystem for each one.

There's no "framework" deciding when things happen — the loop just runs
top to bottom, 50-ish times a second, for the whole match. If you want to
change what a button does, this is the only file you need to touch.

**Controls:**
| Input | Action |
|---|---|
| Left stick | Drive (forward/strafe) |
| Right stick X | Turn |
| Right trigger (hold) | Spin up flywheel — speed auto-picked by distance to goal |
| Right bumper (hold) | Intake in |
| Left bumper (hold) | Intake out (spit) |
| B (hold) | Feed belt into shooter |
| A (hold) | Rapid-fire pusher mode |
| X (press) | Retract all pushers |
| Y (press) | Extend all pushers |

### `subsystems/drive/Constants.java` — drivetrain settings *(unchanged)*
Not touched — it was already simple and had nothing to do with WPILib. This
is where your 4 drive motor names (`FL`, `FR`, `BL`, `BR`), the Pinpoint
odometry computer's name/settings, and Pedro Pathing's PID tuning values
live. If you ever re-tune the drivetrain, this is the file to edit.

### `subsystems/drive/Drive.java` — controls the wheels
Wraps Pedro Pathing's `Follower` object. Three things it can do:
- `drive(forward, strafe, turn)` — moves the robot from joystick input
- `update()` — must be called every loop so odometry stays accurate
- `distanceTo(x, y)` — straight-line distance from the robot to any field
  point. **This is what the shooter uses to know how far the goal is.**

### `subsystems/drive/Tuning.java` — odometry tuning menu *(unchanged)*
This isn't something your team wrote — it's a standard file that ships
with Pedro Pathing itself, giving you a menu of OpModes for tuning your
odometry pods and PID values. Left completely alone. You'll want this the
first time you set up odometry on a new robot.

### `subsystems/shooter/Shooter.java` — controls the flywheel
Talks straight to the two flywheel motors (`leftShooter`, `rightShooter`).
No PID library — just the actual formula, written out:
```
power = kP × (target speed − current speed) + kF × (target speed)
```
That's the exact same math the old robot used (its "I" and "D" terms were
already set to 0, so nothing behavior-wise changed — we just stopped
importing a whole PID class to do 2 lines of math).

Key method: **`setTargetRpmForDistance(distance)`** — this is the
"distance from goal" feature you asked for. It picks a flywheel speed using
a simple straight-line formula (`y = mx + b`) based on how far away the
goal is.

### `subsystems/shooter/ShooterConstants.java` — flywheel tuning numbers
All the numbers you'll actually want to tweak, in one place, readable from
FTC Dashboard/Panels live:
- `kP`, `kF` — same PID values as before, copied over exactly
- `baseRpm`, `rpmPerInch` — the distance→speed formula. **You'll need to
  tune these two** by testing at a couple of distances (instructions are
  in the code comments).
- `goalX`, `goalY` — where the goal is on the field, in the same (x, y)
  coordinate system Pedro Pathing/odometry uses. **You'll need to fill
  these in** — drive the robot up to the goal, read its pose off
  telemetry, and copy those numbers here.

### `subsystems/indexer/IntakeIndexer.java` — intake, belt, pushers
Controls the intake motor, belt motor, and the 3 pusher servos that hold
balls in their slots. Plain methods: `run()`, `stop()`,
`retractAllPushers()`, `extendAllPushers()`, `setRapidFire()`. Same servo
positions as before — physically nothing about the robot changed.

> ⚠️ One quirk kept on purpose: the servo named `"pusher_3"` in your
> hardware config is actually the **middle** pusher, and `"pusher_2"` is
> the **front** one. That's backwards-sounding but it matches how the
> robot is actually wired — don't "fix" the names unless you also relabel
> the hardware config.

### `util/KTelemetry.java` — debug text helper *(unchanged)*
Small helper that sends `addData(...)` calls to both the Driver Station
screen and FTC Panels (the dashboard) at the same time, so you only write
telemetry once. Only moved from `lib/util/` to `util/` — nothing else
changed.

---

## What's still empty / needs your input

We can't invent these — they depend on your actual field and robot, and
you said "doesn't need to work perfectly," so these are placeholders:

- **`ShooterConstants.goalX` / `goalY`** — currently `0, 0`. Needs to be
  the real goal position on your field.
- **`ShooterConstants.baseRpm` / `rpmPerInch`** — currently rough guesses.
  Needs actual test-shooting to tune.

Everything else (motor names, servo positions, PID values, Pedro Pathing
config) was copied over exactly from your working robot — physically
nothing changed, so it should drive and shoot the same as before, just
now aim automatically based on distance.

## If you want auto or turret rotation back later

Both are gone from this version, not just disabled. If you want either
back:
- **Auto:** you'll need to write a new autonomous OpMode using
  `drive.getPathBuilder()` / Pedro Pathing directly (the deleted
  `blueAuto.java` used the old Command framework, so it's not a drop-in
  copy — but the *logic* of what it did is still a fine reference if you
  kept a copy of the original zip).
- **Turret rotation:** the deleted `Diffy.java` (in your original zip) is
  the file to bring back and re-simplify the same way we did the other
  subsystems — raw servo/encoder calls, no `SubsystemBase`/`Command`.

## Gradle changes (for whoever manages the build files)

- Removed the `edu.wpi.first.GradleRIO` and `WpilibTools` plugins, and the
  `wpiutil`/`wpimath`/`wpiunits`/`wpinet` dependencies — nothing imports
  them anymore.
- Removed `org.ftclib.ftclib:core` (the real FTCLib) — it was only used by
  the now-deleted `Vision.java`.
- Removed `com.bylazar:limelightproxy` and the Limelight-related maven
  repo — no longer used.
- Removed `commons-math3`, `jackson-databind`, `ejml-simple`,
  `json-simple`, `quickbuf-runtime`, `okhttp` — these were all unused
  transitive leftovers from the WPILib setup; nothing in the actual code
  imported them.
- Removed the `OpModeAnnotationProcessor.jar` reference — that was for the
  deleted vendored FTCLib copy.
- Kept: Pedro Pathing, FTC Dashboard/Panels (`bylazar:fullpanels`), and
  all the core FTC SDK modules.
