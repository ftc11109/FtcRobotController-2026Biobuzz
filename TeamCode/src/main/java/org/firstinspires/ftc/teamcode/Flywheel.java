package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

public class Flywheel {
    DcMotorEx flywheelMotor;
    Gamepad driver;
    static final double wheelDiameter = 3.5;
    static final double wheelCircumfrence = wheelDiameter * Math.PI * 2;



    public Flywheel(HardwareMap hardwareMap, Gamepad gamepad1) {
        flywheelMotor = hardwareMap.get(DcMotorEx.class, "flywheel_motor");
        //flywheelMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        //PIDFCoefficients pidf = new PIDFCoefficients(0.0, 0.0, 0.0, 0.0);
        //flywheelMotor.setPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER, pidf);
        flywheelMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        driver = gamepad1;
    }
    public void tick() {
        //#TODO: ADD TICK METHOD
        if(driver.x) { //stop
            this.setSpeed(0);
        }
        if(driver.y) { //pollen
            this.setSpeed(1125);
        }
        if(driver.b) { //nectar
            this.setSpeed(2525);
        }
    }
    public void setSpeed(int speed) {
        flywheelMotor.setVelocity(speed);
    }
}
