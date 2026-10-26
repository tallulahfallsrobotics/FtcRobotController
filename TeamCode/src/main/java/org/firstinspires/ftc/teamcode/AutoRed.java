package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import static com.pedropathing.ivy.Scheduler.schedule;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

@Autonomous(name = "Auto Red")
public class AutoRed extends LinearOpMode {


    @Override
    public void runOpMode() {

        DcMotor backLeft = hardwareMap.get(DcMotor.class, "BackLeft");
        DcMotor backRight = hardwareMap.get(DcMotor.class, "BackRight");
        DcMotor frontLeft = hardwareMap.get(DcMotor.class, "FrontLeft");
        DcMotor frontRight = hardwareMap.get(DcMotor.class, "FrontRight");

        DcMotor intake = hardwareMap.get(DcMotor.class, "Intake");

        DcMotor middleLauncher = hardwareMap.get(DcMotor.class, "MiddleLauncher");
        DcMotor backLauncher = hardwareMap.get(DcMotor.class, "BackLauncher");

        Servo lift = hardwareMap.get(Servo.class, "Lift");


        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        backLauncher.setDirection(DcMotor.Direction.REVERSE);



        waitForStart();

        if (opModeIsActive()) {

            while (opModeIsActive()) {

                telemetry.update();
            }
        }
    }

    public class P {

        private final PoseFactory poseFactory = PoseFactory.degrees();

        private final Pose gGOGO = poseFactory.of(55.8186, 7.8186, 90);
        private final Pose away = poseFactory.of(57.0885, 24.2083, 85.5696);
        private final Pose point2 = poseFactory.of(87.6673, 12.2891, -60.3253);
        private final Pose point2Control1 = poseFactory.of(81.1635, 23.9141, 0);
        private final Pose point3Start = poseFactory.of(87.6673, 12.2891, -67);
        private final Pose point3 = poseFactory.of(56.6564, 20.541, 90);
        private final Pose point4 = poseFactory.of(40.7974, 130.6404, 53.1798);
        private final Pose point4Control1 = poseFactory.of(5.0795, 83.5933, 0);
        private final Pose point5 = poseFactory.of(58.9699, 116.2853, -88.5422);
        private final Pose point5Control1 = poseFactory.of(58.6058, 134.1263, 0);
        private final Pose point6 = poseFactory.of(11.4391, 107.3615, 10.6333);

        public Path away() {
            return Paths.line(gGOGO, away).tangent();
        }

        public Path path2() {
            return Paths.curve(away, point2Control1, point2).tangent();
        }

        public Path path3() {
            return Paths.line(point3Start, point3).linear(point3Start, point3);
        }

        public Path path4() {
            return Paths.curve(point3, point4Control1, point4).tangent();
        }

        public Path path5() {
            return Paths.curve(point4, point5Control1, point5).tangent();
        }

        public Path path6() {
            return Paths.line(point5, point6).reverseTangent();
        }
    }
}
