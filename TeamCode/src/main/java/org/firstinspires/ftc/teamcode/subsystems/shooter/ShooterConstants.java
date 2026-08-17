package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.bylazar.configurables.annotations.Configurable;

@Configurable
public class ShooterConstants {
    public static double kP = 20;
    public static double kF = 0.7;

    public static double baseSpeed = 0.5;
    public static double speedPerInch = 0.01;

    public static double goalX = 0;
    public static double goalY = 0;
}
