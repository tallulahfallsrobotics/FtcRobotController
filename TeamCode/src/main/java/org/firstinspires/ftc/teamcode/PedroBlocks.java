
package org.firstinspires.ftc.teamcode;


import org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.robotcore.external.ExportToBlocks;

import com.pedropathing.follower.Follower;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import java.util.ArrayList;
import java.util.List;

import static com.pedropathing.api.Paths.*;

public class PedroBlocks extends BlocksOpModeCompanion {

    private static Follower follower;

    private static final PoseFactory poses =
            PoseFactory.degrees();

    private static final List<Path> segments =
            new ArrayList<>();

    private static Path completedPath;

    // INITIALIZE PEDRO
    @ExportToBlocks
    public static void initializePedro() {
        follower = Constants.create(hardwareMap);
    }

    // SET ROBOT STARTING POSITION
    @ExportToBlocks
    public static void setStartingPose(
            double x, double y, double heading) {

        if (follower == null) return;

        follower.setPose(poses.of(x, y, heading));
    }

    // START NEW PATH
    @ExportToBlocks
    public static void startNewPath() {
        segments.clear();
        completedPath = null;
    }

    // ADD STRAIGHT LINE
    @ExportToBlocks
    public static void addLine(
            double sx, double sy,
            double sh,
            double ex, double ey,
            double eh) {

        Pose start = poses.of(sx, sy, sh);
        Pose end = poses.of(ex, ey, eh);

        segments.add(
                line(start, end).linear(start, end)
        );
    }

    // ADD BEZIER CURVE
    @ExportToBlocks
    public static void addCurve(
            double sx, double sy,
            double sh,
            double cx, double cy,
            double ex, double ey,
            double eh) {

        Pose start = poses.of(sx, sy, sh);
        Pose control = poses.of(cx, cy, sh);
        Pose end = poses.of(ex, ey, eh);

        segments.add(
                curve(start, control, end)
                        .linear(start, end)
        );
    }

    // BUILD COMPLETE PATH
    @ExportToBlocks
    public static boolean buildPath() {

        if (segments.isEmpty()) {
            completedPath = null;
            return false;
        }

        completedPath = path(
                segments.toArray(new Path[0])
        );

        return true;
    }

    // EXECUTE PATH
    @ExportToBlocks
    public static boolean runPath() {

        if (follower == null || completedPath == null) {
            return false;
        }

        follower.follow(completedPath);
        return true;
    }

    // MUST BE CALLED CONTINUOUSLY
    @ExportToBlocks
    public static void updatePedro() {

        if (follower != null) {
            follower.update();
        }
    }

    // CHECK IF ROBOT IS MOVING
    @ExportToBlocks
    public static boolean isPedroBusy() {

        return follower != null && follower.isBusy();
    }

    // CHECK IF ROBOT IS FOLLOWING
    @ExportToBlocks
    public static boolean isFollowing() {

        return follower != null && follower.following();
    }

    // STOP ROBOT
    @ExportToBlocks
    public static void stopPedro() {

        if (follower != null) {
            follower.stop();
        }
    }

    // GET ROBOT POSITION
    @ExportToBlocks
    public static double getRobotX() {
        return follower == null ? 0 : follower.pose().x();
    }

    @ExportToBlocks
    public static double getRobotY() {
        return follower == null ? 0 : follower.pose().y();
    }

    @ExportToBlocks
    public static int getSegmentCount() {
        return segments.size();
    }
}
