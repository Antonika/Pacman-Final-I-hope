package org.firstinspires.ftc.teamcode.subsystems.drive;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Drive {
    private final Follower follower;

    public Drive(HardwareMap hwMap) {
        follower = Constants.createFollower(hwMap);
        follower.setPose(new Pose(0, 0, 0));
        follower.startTeleopDrive();
    }

    public void update() {
        follower.update();
    }

    public void drive(double forward, double strafe, double turn) {
        follower.setTeleOpDrive(forward, strafe, turn, false);
    }

    public Pose getPose() {
        return follower.getPose();
    }

    public double distanceTo(double x, double y) {
        double dx = x - getPose().getX();
        double dy = y - getPose().getY();
        return Math.hypot(dx, dy);
    }
}
