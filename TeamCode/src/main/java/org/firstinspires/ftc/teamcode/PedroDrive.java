package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;   // change if your Constants is in a different package

@TeleOp(name = "PedroDrive")
public class PedroDrive extends OpMode {

    private Follower follower;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
    }

    @Override
    public void loop() {
        // Robot-centric drive with automatic hold when sticks are released
        ManualDrive.driveOrHold(
                follower,
                -gamepad1.left_stick_y,   // forward
                -gamepad1.left_stick_x,   // strafe
                -gamepad1.right_stick_x   // turn
        );

        follower.update();
    }
}