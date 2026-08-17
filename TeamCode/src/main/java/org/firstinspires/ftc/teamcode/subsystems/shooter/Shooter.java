package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.arcrobotics.ftclib.hardware.motors.Motor;
import com.arcrobotics.ftclib.hardware.motors.MotorGroup;
import com.qualcomm.robotcore.hardware.HardwareMap;

import java.util.List;

public class Shooter {

    private final MotorGroup flywheel;

    public Shooter(HardwareMap hwMap) {
        Motor left = new Motor(hwMap, "leftShooter", Motor.GoBILDA.BARE);
        Motor right = new Motor(hwMap, "rightShooter", Motor.GoBILDA.BARE);
        left.setInverted(true);

        flywheel = new MotorGroup(left, right);
        flywheel.setRunMode(Motor.RunMode.VelocityControl);
        flywheel.setVeloCoefficients(ShooterConstants.kP, 0, 0);
        flywheel.setFeedforwardCoefficients(0, ShooterConstants.kF);
    }

    public void setTargetForDistance(double distanceInches) {
        double target = ShooterConstants.baseSpeed + ShooterConstants.speedPerInch * distanceInches;
        flywheel.set(Math.max(0, Math.min(1, target)));
    }

    public void stop() {
        flywheel.stopMotor();
    }

    public List<Double> getVelocities() {
        return flywheel.getVelocities();
    }
}
