package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Transfer {
    //motor and servo defs
    DcMotor slideMotor;
    Servo pollenServo;
    Servo nectarServo;
    Servo flowerServo;
    DcMotor tiltMotor;
    Gamepad copilot;
    Gamepad driver;
    static final float ticksPerRev = 288;
    static final float ticksPerDegree = ticksPerRev / 360;
    static final double pulleyDiameter = 2;
    static final float pulleyCircumference = (float) (Math.PI * pulleyDiameter);
    static final float revPerStringInch = pulleyCircumference / (float) (Math.PI * 2);
    static final float ticksPerStringInch = revPerStringInch * 288;
    static final int ticksPerLiftInch = (int) ticksPerStringInch / 2;
    static final double shootHeight = 4;
    static final double flowerHeight = 4;


    public Transfer(HardwareMap hardwareMap, Gamepad gamepad1, Gamepad gamepad2) {
        slideMotor = hardwareMap.get(DcMotor.class, "lift_motor");
        slideMotor.setTargetPosition(0);
        slideMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        slideMotor.setPower(1.0);
        pollenServo = hardwareMap.get(Servo.class, "pollen_servo");
        nectarServo = hardwareMap.get(Servo.class, "nectar_servo");
        flowerServo = hardwareMap.get(Servo.class, "flower_servo");
        tiltMotor = hardwareMap.get(DcMotor.class, "tilt_motor");
        tiltMotor.setTargetPosition(coreHexDegToTicks(5));
        tiltMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        tiltMotor.setPower(1.0);
        copilot = gamepad2;
        driver = gamepad1;
    }
    public int coreHexDegToTicks(double deg) {
        return (int) (deg * ticksPerDegree);
    }
    public int liftInchesToSlideTicks(double inches) {
        return (int) ((inches / 2) / pulleyCircumference * 288);
    }
    public void tick() {
        //Slide controls
        if(copilot.x) {
            slideMotor.setTargetPosition(liftInchesToSlideTicks(0));
            pollenServo.setPosition(0.5);
            nectarServo.setPosition(0.5);
            flowerServo.setPosition(0.5);
            tiltMotor.setTargetPosition(coreHexDegToTicks(0));

        }
        if(copilot.a) {
            slideMotor.setTargetPosition(liftInchesToSlideTicks(shootHeight));
            //tiltMotor.setTargetPosition(coreHexDegToTicks(-10));
        }
        if(copilot.b) {
            slideMotor.setTargetPosition(liftInchesToSlideTicks(flowerHeight));
            //tiltMotor.setTargetPosition(coreHexDegToTicks(10));
        }
        //flower gate controls
        if(slideMotor.getCurrentPosition() > liftInchesToSlideTicks(flowerHeight) - liftInchesToSlideTicks(0.25) && slideMotor.getTargetPosition() == liftInchesToSlideTicks(flowerHeight)){
            if(driver.left_bumper) {
                flowerServo.setPosition(1.0);
            }
            if(driver.left_trigger_pressed) {
                flowerServo.setPosition(0.0);
            }
        }
        //shooting gate controls
        if(slideMotor.getCurrentPosition() > liftInchesToSlideTicks(shootHeight) - liftInchesToSlideTicks(0.25) && slideMotor.getTargetPosition() == liftInchesToSlideTicks(shootHeight)) {
            if(driver.left_bumper) {
                pollenServo.setPosition(1.0);
            }
            if(driver.left_trigger_pressed) {
                nectarServo.setPosition(0.0);
            }
        }
        if(Math.abs(slideMotor.getCurrentPosition() - slideMotor.getTargetPosition()) < 6) {
            slideMotor.setPower(0.1);
        }
        else {
            slideMotor.setPower(1.0);
        }
    }
}
