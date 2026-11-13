package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static org.firstinspires.ftc.teamcode.Configuration.liftBottom;
import static org.firstinspires.ftc.teamcode.Configuration.liftTop;
import static org.firstinspires.ftc.teamcode.Configuration.backLauncherPollenSpeed;
import static org.firstinspires.ftc.teamcode.Configuration.middleLauncherPollenSpeed;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "RedAuto", group = "RedAuto")
public class RedAuto extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(9.257, 34.7758, 180);
    private final Pose away = poseFactory.of(57.7497, 10.5432, 270);
    private final Pose awayControl1 = poseFactory.of(44.9626, 47.3389, 0);
    private final Pose point2 = poseFactory.of(57.8489, 25.1682, -90.3888);
    private final Pose point3 = poseFactory.of(41.6565, 126.9051, 54.6098);
    private final Pose point3Control1 = poseFactory.of(5.4868, 46.257, 0);
    private final Pose point3Control2 = poseFactory.of(31.1674, 112.4447, 0);
    private final Pose point4 = poseFactory.of(43.2375, 105.2687, 0);
    private final Pose point4Segment1Heading = poseFactory.of(43.2375, 105.2687, 53);
    private final Pose point4Segment2Start = poseFactory.of(43.2375, 105.2687, 53);
    private final Pose point4Segment2End = poseFactory.of(43.2375, 105.2687, 0);
    private final Pose point5 = poseFactory.of(60.8536, 130.979, 90.5717);
    private final Pose point5Control1 = poseFactory.of(61.2726, 98.032, 0);
    private final Pose point6 = poseFactory.of(60.2445, 110.204, 88.3208);
    private final Pose point7 = poseFactory.of(10.7477, 114.3583, -4.7975);

    //private DcMotor intake;
    private DcMotorEx middleLauncher;
    private DcMotorEx backLauncher;
    private Servo lift;

    // Autonomous routine

    private Command launchSequence() {
        return sequential(

                instant(() -> lift.setPosition(liftTop)),
                instant(() ->  backLauncher.setVelocity(backLauncherPollenSpeed)),
                instant(() -> middleLauncher.setVelocity(middleLauncherPollenSpeed)),

                waitMs(1000),

                instant(() -> lift.setPosition(liftBottom)),
                waitMs(500),
                instant(() -> lift.setPosition(liftTop)),

                waitMs(500),
                instant(() -> lift.setPosition(liftBottom)),
                waitMs(500),
                instant(() -> lift.setPosition(liftTop)),

                waitMs(500),
                instant(() -> lift.setPosition(liftBottom)),
                waitMs(500),
                instant(() -> lift.setPosition(liftTop)),

                instant(() ->  backLauncher.setVelocity(0)),
                instant(() -> middleLauncher.setVelocity(0))
        );
    }
    public Command autoRoutine() {
        return sequential(
                follow(follower, away()),
                follow(follower, path2()),
                launchSequence(),
                follow(follower, path3()),
                follow(follower, path4()),
                follow(follower, path5()),
                follow(follower, path6()),
                follow(follower, path7())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        lift.setPosition(0.2);
        //intake = hardwareMap.get(DcMotor.class, "Intake");
        middleLauncher = hardwareMap.get(DcMotorEx.class, "MiddleLauncher");
        backLauncher = hardwareMap.get(DcMotorEx.class, "BackLauncher");
        lift = hardwareMap.get(Servo.class, "Lift");

        middleLauncher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLauncher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path away() {
        return Paths.curve(start, awayControl1, away).linear(start, away);
    }

    public Path path2() {
        return Paths.line(away, point2).reverseTangent();
    }

    public Path path3() {
        return Paths.curve(point2, point3Control1, point3Control2, point3).tangent();
    }

    public Path path4() {
        return Paths.line(point3, point4).heading(Interpolator.piecewise().until(0.249, Interpolator.constant(point4Segment1Heading)).until(1, Interpolator.linear(point4Segment2Start, point4Segment2End)));
    }

    public Path path5() {
        return Paths.curve(point4, point5Control1, point5).tangent();
    }

    public Path path6() {
        return Paths.line(point5, point6).reverseTangent();
    }

    public Path path7() {
        return Paths.line(point6, point7).reverseTangent();
    }
}