package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.Range;
import static org.firstinspires.ftc.teamcode.Configuration.*;

@TeleOp(name = "Constant Testing", group = "Linear OpMode")
public class ConstantTesting extends LinearOpMode {

    int middleRPM = 0;
    int backRPM = 0;
    double liftTop = 0.7;

    @Override
    public void runOpMode() {

        DcMotorEx middleLauncher = hardwareMap.get(DcMotorEx.class, "MiddleLauncher");
        DcMotorEx backLauncher = hardwareMap.get(DcMotorEx.class, "BackLauncher");
        Servo lift = hardwareMap.get(Servo.class, "Lift");

        middleLauncher.setDirection(DcMotor.Direction.FORWARD);
        backLauncher.setDirection(DcMotor.Direction.REVERSE);

        middleLauncher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLauncher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            //=====MIDDLE RPM=====//
            if (gamepad1.dpad_up) {
                middleRPM += 100;
            }
            if (gamepad1.dpad_down) {
                middleRPM -= 100;
            }

            //=====BACK RPM=====//
            if (gamepad1.y) {
                backRPM += 100;
            }
            if (gamepad1.a) {
                backRPM -= 100;
            }

            //=====LIFT=====//
            if (gamepad1.dpad_right) {
                liftTop -= 0.05;
            }
            if (gamepad1.dpad_left) {
                liftTop += 0.05;
            }

            // Lift Max
            if (liftTop > 0.7) liftTop = 0.7;
            if (liftTop < 0.5) liftTop = 0.5;

            //=====RPM TO TPS FORMULA=====//
            // (RPM / 60) * 28 ticks/rev
            double midTPS = (middleRPM / 60.0) * 28;
            double backTPS   = (backRPM   / 60.0) * 28;

            //=====MOTORS=====//
            middleLauncher.setVelocity(midTPS);
            backLauncher.setVelocity(backTPS);

            //=====SERVO=====//
            lift.setPosition((0.7 - (0.7 - liftTop)) * gamepad1.right_trigger);

            //===== TELEMETRY =====//
            telemetry.addData("Middle RPM:", middleRPM);
            telemetry.addData("Back RPM: ", backRPM);
            telemetry.addData("Servo Top: ", liftTop);
            telemetry.addData("Middle tps: ", midTPS);
            telemetry.addData("Back tps: ", backTPS);
            telemetry.update();
        }
    }
}