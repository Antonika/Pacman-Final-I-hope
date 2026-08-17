package org.firstinspires.ftc.teamcode.util;

import com.bylazar.telemetry.TelemetryManager;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class KTelemetry {
    Telemetry tele;
    TelemetryManager pTele;
    private String subsystem = null;

    public KTelemetry(Telemetry tele, TelemetryManager pTele) {
        this.tele = tele;
        this.pTele = pTele;
    }

    public KTelemetry(Telemetry tele, TelemetryManager pTele, String subsys) {
        this.tele = tele;
        this.pTele = pTele;
        this.subsystem = subsys;
    }

    public void addData(String name, Object data) {
        if (subsystem == null) {
            tele.addData(name, data);
            pTele.addData(name, data);
        } else {
            tele.addData("["+subsystem+"}" + ": " + name, data);
            pTele.addData("["+subsystem+"}" + ": " + name, data);
        }
    }

    public void addLine(String line){
        tele.addLine(line);
        pTele.addLine(line);
    }

    public void update() {
        tele.update();
        pTele.update();
    }

}