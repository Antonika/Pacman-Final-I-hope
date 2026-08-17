package org.firstinspires.ftc.teamcode.subsystems.indexer;

import com.arcrobotics.ftclib.hardware.motors.Motor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class IntakeIndexer {

    private static final double BACK_PUSHER_RETRACT = 0.085;
    private static final double BACK_PUSHER_PUSH = 0.15;
    private static final double PUSHER_RETRACT = 1.0;
    private static final double PUSHER_PUSH = 0.935;

    private final Motor intakeMotor;
    private final Motor beltMotor;
    private final Servo backPusher;
    private final Servo midPusher;
    private final Servo frontPusher;

    public IntakeIndexer(HardwareMap hwMap) {
        intakeMotor = new Motor(hwMap, "intake");
        beltMotor = new Motor(hwMap, "indexerBelt");
        intakeMotor.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);
        beltMotor.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);
        intakeMotor.setInverted(true);

        backPusher = hwMap.get(Servo.class, "backPusher");
        midPusher = hwMap.get(Servo.class, "pusher_3");
        frontPusher = hwMap.get(Servo.class, "pusher_2");

        retractAllPushers();
    }

    public void run(double power) {
        run(power, power);
    }

    public void run(double intakePower, double beltPower) {
        intakeMotor.set(intakePower);
        beltMotor.set(beltPower);
    }

    public void stop() {
        intakeMotor.stopMotor();
        beltMotor.stopMotor();
    }

    public void retractAllPushers() {
        backPusher.setPosition(BACK_PUSHER_RETRACT);
        midPusher.setPosition(PUSHER_RETRACT);
        frontPusher.setPosition(PUSHER_RETRACT);
    }

    public void extendAllPushers() {
        backPusher.setPosition(BACK_PUSHER_PUSH);
        midPusher.setPosition(PUSHER_PUSH);
        frontPusher.setPosition(PUSHER_PUSH);
    }

    public void setRapidFire(boolean on) {
        backPusher.setPosition(on ? BACK_PUSHER_PUSH : BACK_PUSHER_RETRACT);
        midPusher.setPosition(on ? PUSHER_PUSH : PUSHER_RETRACT);
    }
}
