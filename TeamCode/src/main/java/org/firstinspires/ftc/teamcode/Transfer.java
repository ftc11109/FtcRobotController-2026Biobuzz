package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import java.util.concurrent.TimeUnit;

public class Transfer {
    private ElapsedTime runtime;
    //motor and servo defs
    DcMotor slideMotor;
    Servo pollenServo;
    Servo nectarServo;
    Servo flowerServo;
    DcMotorEx tiltMotor;
    Gamepad copilot;
    Gamepad driver;
    static final float ticksPerRev = 288;
    static final float ticksPerDegree = ticksPerRev / 360;
    static final double pulleyDiameter = 2;
    static final float pulleyCircumference = (float) (Math.PI * pulleyDiameter);
    static final float revPerStringInch = pulleyCircumference / (float) (Math.PI * 2);
    static final float ticksPerStringInch = revPerStringInch * 288;
    static final int ticksPerLiftInch = (int) ticksPerStringInch / 2;
    static final double pollenHeight = 4;
    static final double nectarHeight = 4;
    static final double flowerHeight = 4;
    enum STATES {
        IDLE,
        RAISING_TO_POLLEN,
        POLLEN_HEIGHT,
        RAISING_TO_NECTAR,
        NECTAR_HEIGHT,
        RAISING_TO_FLOWER,
        FLOWER_HEIGHT,
        RESETTING_SERVOS,
        LOWERING
    };
    STATES state = STATES.IDLE;
    double pollenClosed = 0;
    double pollenOpen = 1;
    double nectarClosed = 1;
    double nectarOpen = 0;
    double servoCloseStartTime = 0;


    public Transfer(HardwareMap hardwareMap, Gamepad gamepad1, Gamepad gamepad2, ElapsedTime runtime) {
        slideMotor = hardwareMap.get(DcMotor.class, "lift_motor");
        slideMotor.setTargetPosition(0);
        slideMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        slideMotor.setPower(1.0);
        slideMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        pollenServo = hardwareMap.get(Servo.class, "pollen_servo");
        nectarServo = hardwareMap.get(Servo.class, "nectar_servo");
        flowerServo = hardwareMap.get(Servo.class, "flower_servo");
        tiltMotor = hardwareMap.get(DcMotorEx.class, "tilt_motor");
        tiltMotor.setTargetPosition(coreHexDegToTicks(0));
        tiltMotor.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);
        tiltMotor.setPower(1.0);
        copilot = gamepad2;
        driver = gamepad1;
        this.runtime = runtime;
    }
    public int coreHexDegToTicks(double deg) {
        return (int) (deg * ticksPerDegree) + 4;
    }
    public int liftInchesToSlideTicks(double inches) {
        return (int) ((inches / 2) / pulleyCircumference * 288);
    }
    public void tick() {
        //Change from raising state to at position state
        if(Math.abs(slideMotor.getTargetPosition() - slideMotor.getCurrentPosition()) < 6) {
            switch(state) {
                case RAISING_TO_POLLEN:
                    state = STATES.POLLEN_HEIGHT;
                    break;
                case RAISING_TO_NECTAR:
                    state = STATES.NECTAR_HEIGHT;
                    break;
                case RAISING_TO_FLOWER:
                    state = STATES.FLOWER_HEIGHT;
            }
        }
        if(state == STATES.RESETTING_SERVOS && runtime.now(TimeUnit.MILLISECONDS) > servoCloseStartTime + 1200) {
            state = STATES.IDLE;
            slideMotor.setTargetPosition(0);
        }
        //Slide controls

        if(copilot.a) {
            flower();
        }
        if(copilot.b) {
            nectar();
        }
        if(copilot.y) {
            pollen();
        }
        if(copilot.x) {
            reset();
        }

        if(state == STATES.POLLEN_HEIGHT && (driver.leftTriggerWasPressed())) {
            pollenServo.setPosition(pollenOpen);
        }
        if(state == STATES.NECTAR_HEIGHT && (driver.leftTriggerWasPressed())) {
            nectarServo.setPosition(nectarOpen);
        }

        if(state == STATES.FLOWER_HEIGHT) {
            if(driver.leftTriggerWasPressed()) {
                flowerServo.setPosition(0);
            }
            if(driver.leftBumperWasPressed()) {
                flowerServo.setPosition(1);
            }
        }

        if(slideMotor.getCurrentPosition() < 6) {
            slideMotor.setPower(0.2);
        }
        else {
            slideMotor.setPower(1.0);
        }
    }
    public void pollen() {
        if(this.state == STATES.IDLE) {
            this.state = STATES.RAISING_TO_POLLEN;
            slideMotor.setTargetPosition(liftInchesToSlideTicks(pollenHeight));
        }
    }
    public void nectar() {
        if(this.state == STATES.IDLE) {
            this.state = STATES.RAISING_TO_NECTAR;
            slideMotor.setTargetPosition(liftInchesToSlideTicks(nectarHeight));
        }
    }
    public void flower() {
        if(this.state == STATES.IDLE) {
            this.state = STATES.RAISING_TO_FLOWER;
            slideMotor.setTargetPosition(liftInchesToSlideTicks(flowerHeight));
        }
    }
    public void reset() {
        state = STATES.RESETTING_SERVOS;
        pollenServo.setPosition(pollenClosed);
        nectarServo.setPosition(nectarClosed);
        flowerServo.setPosition(0.5);
        servoCloseStartTime = runtime.now(TimeUnit.MILLISECONDS);
    }
}
