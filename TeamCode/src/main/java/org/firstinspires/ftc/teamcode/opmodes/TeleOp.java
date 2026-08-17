package org.firstinspires.ftc.teamcode.opmodes;

import com.arcrobotics.ftclib.gamepad.GamepadEx;
import com.arcrobotics.ftclib.gamepad.GamepadKeys;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.subsystems.drive.Drive;
import org.firstinspires.ftc.teamcode.subsystems.indexer.IntakeIndexer;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.shooter.ShooterConstants;
import org.firstinspires.ftc.teamcode.util.KTelemetry;

import java.util.List;

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(name = "TeleOp", group = "TeleOp")
public class TeleOp extends LinearOpMode {

    @Override
    public void runOpMode() {
        KTelemetry tele = new KTelemetry(telemetry, PanelsTelemetry.INSTANCE.getTelemetry());
        GamepadEx driverOp = new GamepadEx(gamepad1);
        Drive drive = new Drive(hardwareMap);
        Shooter shooter = new Shooter(hardwareMap);
        IntakeIndexer indexer = new IntakeIndexer(hardwareMap);

        List<LynxModule> allHubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : allHubs) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        waitForStart();

        while (opModeIsActive()) {
            for (LynxModule hub : allHubs) {
                hub.clearBulkCache();
            }

            drive.drive(-driverOp.getLeftY(), -driverOp.getLeftX(), -driverOp.getRightX());

            if (driverOp.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) > 0.5) {
                double distance = drive.distanceTo(ShooterConstants.goalX, ShooterConstants.goalY);
                shooter.setTargetForDistance(distance);
            } else {
                shooter.stop();
            }

            if (driverOp.getButton(GamepadKeys.Button.RIGHT_BUMPER)) {
                indexer.run(1.0);
            } else if (driverOp.getButton(GamepadKeys.Button.LEFT_BUMPER)) {
                indexer.run(-1.0);
            } else if (driverOp.getButton(GamepadKeys.Button.B)) {
                indexer.run(0.0, 1.0);
            } else if (driverOp.getButton(GamepadKeys.Button.A)) {
                indexer.setRapidFire(true);
            } else {
                indexer.setRapidFire(false);
                indexer.stop();
            }

            if (driverOp.wasJustPressed(GamepadKeys.Button.X)) {
                indexer.retractAllPushers();
            }
            if (driverOp.wasJustPressed(GamepadKeys.Button.Y)) {
                indexer.extendAllPushers();
            }

            drive.update();

            List<Double> flywheelVelocities = shooter.getVelocities();
            tele.addData("Shooter Left Velocity", flywheelVelocities.get(0));
            tele.addData("Shooter Right Velocity", flywheelVelocities.get(1));
            tele.addData("Distance to goal", drive.distanceTo(ShooterConstants.goalX, ShooterConstants.goalY));
            tele.update();

            driverOp.readButtons();
        }
    }
}
