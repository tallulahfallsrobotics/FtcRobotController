package org.firstinspires.ftc.teamcode;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name = "launchOnlyPedro", group = "launchOnlyPedro")
public class launchOnlyPedro extends LinearOpMode {

    private DcMotorEx backLauncher;
    private DcMotorEx middleLauncher;
    private Servo lift;

    // ===== Launch sequence state =====
    private int flickCount = 0;
    private int flickPhase = 0;          // 0 = go to 1.0, 1 = return to 0.0, 2 = waiting
    private final ElapsedTime flickTimer = new ElapsedTime();

    // ===================== LAUNCH SEQUENCE =====================
    private Command launchSequence() {
        return Command.build()
                .setStart(() -> {
                    // Spin both launchers
                    backLauncher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                    middleLauncher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                    backLauncher.setVelocity(67);
                    middleLauncher.setVelocity(67);

                    // Reset flick state
                    flickCount = 0;
                    flickPhase = 0;
                    flickTimer.reset();
                })
                .setExecute(() -> {
                    // Keep motors at speed
                    backLauncher.setVelocity(67);
                    middleLauncher.setVelocity(67);

                    if (flickCount >= 3) return;

                    if (flickPhase == 0) {
                        // Lift / flick position
                        lift.setPosition(1.0);
                        flickPhase = 1;
                        flickTimer.reset();
                    }
                    else if (flickPhase == 1 && flickTimer.milliseconds() > 200) {
                        // Return / rest position
                        lift.setPosition(0.0);
                        flickPhase = 2;
                        flickTimer.reset();
                    }
                    else if (flickPhase == 2 && flickTimer.milliseconds() > 500) {
                        // Finished waiting → next flick
                        flickCount++;
                        flickPhase = 0;
                    }
                })
                .setDone(() -> flickCount >= 3)
                .requiring(backLauncher, middleLauncher, lift);
    }

    // Just the launch sequence
    public Command autoRoutine() {
        return sequential(
                launchSequence()
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();

        // ===== Hardware map =====
        backLauncher   = hardwareMap.get(DcMotorEx.class, "backLauncher");
        middleLauncher = hardwareMap.get(DcMotorEx.class, "middleLauncher");
        lift           = hardwareMap.get(Servo.class, "lift");

        backLauncher.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        middleLauncher.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            Scheduler.execute();

            telemetry.addData("Flick Count", flickCount);
            telemetry.addData("Flick Phase", flickPhase);
            telemetry.update();
        }
    }
}