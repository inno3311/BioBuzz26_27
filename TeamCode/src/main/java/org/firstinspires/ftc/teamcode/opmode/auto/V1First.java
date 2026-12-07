
package org.firstinspires.ftc.teamcode.opmode.auto;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.api.Paths;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.paths.Path;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;

import static com.pedropathing.api.Paths.*;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.commands.Commands.*;

import org.firstinspires.ftc.teamcode.V1.V1_TeleOp;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.DistanceSensorSS;
import org.firstinspires.ftc.teamcode.subsystems.Flywheel;
import org.firstinspires.ftc.teamcode.subsystems.IntakeHW;
import org.firstinspires.ftc.teamcode.subsystems.LimelightHW;
import org.firstinspires.ftc.teamcode.subsystems.NectarTriggerHW;
import org.firstinspires.ftc.teamcode.subsystems.PollenTriggerHW;

@Autonomous(name = "V1First", group = "Auto")
public class V1First extends OpMode {

    // =====================================
    // PEDRO
    // =====================================

    private Follower follower;

    Flywheel m_flywheel;

    IntakeHW m_intake;

    PollenTriggerHW m_pollenServo;

    NectarTriggerHW m_nectarServo;

    LimelightHW m_limelight3A;

    DistanceSensorSS m_distanceSensor;

    TelemetryManager panels;


    private final PoseFactory poseFactory = PoseFactory.degrees();

    // =====================================
    // AUTONOMOUS POSES
    // =====================================

    private final Pose startPose =
        poseFactory.of(51, 8.75, 270);
    //poseFactory.of(56, 9, 90);

    private final Pose shootPose =
        poseFactory.of(51, 17.75, 270);

    private final Pose intake = poseFactory.of(5.0664, 11.6385, 190);
    private final Pose intakeControl1 = poseFactory.of(43.7845, 9.194, 0);
    private final Pose park = poseFactory.of(11.2487, 98.7113, 270);
    private final Pose parkControl1 = poseFactory.of(8.5918, 36.9105, 270);

    private final Pose inlinetoparkControl1 = poseFactory.of(14.3654, 2.0706, 0);

    private final Pose inlinetopark = poseFactory.of(13.7581, 73.0397, 90);
    private final Pose parkonright = poseFactory.of(8.8438, 122.603, -179.0427);
    private final Pose parkonrightControl1 = poseFactory.of(52.7294, 91.5199, 270);
    private final Pose parkonrightControl2 = poseFactory.of(38.0868, 123.4147, 270);
    private final Pose parkonleft = poseFactory.of(13.7581, 95.0397, 270);

    public final boolean m_isRed = true;

    // =====================================
    // INITIALIZATION
    // =====================================

    @Override
    public void init() {

        // Reset Ivy scheduler
        Scheduler.reset();

        m_flywheel = new Flywheel(this.hardwareMap, "flywheel");
        m_flywheel.applyPIDF();

        m_intake = new IntakeHW(this, "intake");

        m_pollenServo = new PollenTriggerHW(this, "pollenServo");
        m_nectarServo = new NectarTriggerHW(this, "nectarServo");

        m_limelight3A = new LimelightHW(this, "limelight",m_isRed);

        m_distanceSensor = new DistanceSensorSS(this, "distancesensor");

        panels = PanelsTelemetry.INSTANCE.getTelemetry();

        // Initialize Pedro
        follower = Constants.create(hardwareMap);
        // Set starting robot position
        follower.setPose(startPose);
        // Initial localization update
        follower.update();

        telemetry.addLine("Pedro Initialized");
        telemetry.addLine("Ivy Initialized");
        telemetry.update();
    }

    // =====================================
    // INITIALIZATION LOOP
    // =====================================

    @Override
    public void init_loop() {

        // Update localization
        follower.update();

        updateTelemetry();
    }

    // =====================================
    // START AUTONOMOUS
    // =====================================

    @Override
    public void start() {

        // Schedule autonomous routine
        schedule(autoRoutine());
    }

    // =====================================
    // MAIN LOOP
    // =====================================

    @Override
    public void loop() {

        // Update Pedro
        follower.update();

        // Execute Ivy commands
        Scheduler.execute();

        // Update telemetry
        updateTelemetry();
    }

    // =====================================
    // STOP
    // =====================================

    @Override
    public void stop() {

        blackboard.put(V1_TeleOp.BlackboardKeys.START_POSITION,follower.pose());

        // Stop Pedro
        follower.stop();

        // Cancel/reset Ivy commands
        Scheduler.reset();
    }

    // =====================================
    // PATH CREATION
    // =====================================

    private Path startToShoot() {

        return line(startPose, shootPose)
            .linear(startPose, shootPose);
    }

    public Path intake() {
        return curve(shootPose, intakeControl1, intake).constant(intake);
    }
    public Path park() {
        return curve(shootPose, parkControl1, park).constant(park);
    }


    public Path intakeToShoot() {
    return line(intake, shootPose).linear(intake, shootPose);
}

    public Path inlinetopark() {
        return Paths.curve(shootPose, inlinetoparkControl1, inlinetopark).constant(inlinetopark);
    }

    public Path parkonright() {
        return Paths.curve(shootPose, parkonrightControl1, parkonrightControl2, parkonright).tangent();
    }

    public Path parkonleft() {
        return Paths.line(shootPose, parkonleft).tangent();
    }
    // =====================================
    // AUTONOMOUS COMMANDS
    // =====================================



    public Command targetVisibleOpenFireCommand() {

        return sequential(

            // Shoot Pollen
            m_pollenServo.shootPollenCommand,
            waitMs(4000),

            // Close Pollen
            m_pollenServo.closePollenCommand,

            m_intake.stopIntakeCommand,
            follow(follower, inlinetopark()),
            smartParkCommand()
        );
    }

    public Command targetNotVisibleRunAwayCommand()
    {
        return sequential(

            m_intake.stopIntakeCommand,
            follow(follower, park())
        );
    }

    public Command lookHiveRaisedCommand() {
      return conditional(
        () -> m_limelight3A.isHiveRaised(),
        targetVisibleOpenFireCommand(),
        targetNotVisibleRunAwayCommand()
    );
    }
    public Command smartParkCommand() {
        return conditional(
            () -> m_distanceSensor.getSavedValue() < 40,
            follow(follower, parkonright()),
            follow(follower, parkonleft())
        );
    }

    private Command autoRoutine() {

        return sequential(

            m_flywheel.setVelocityCommand,

            // Drive to shooting position
            follow(follower, startToShoot()),

            // Wait for shooter readiness
            waitUntil(() -> m_flywheel.isFlywheelReady()),

            // Shoot Pollen
            m_pollenServo.shootPollenCommand,
          waitMs(4000),

            // Close Pollen
            m_pollenServo.closePollenCommand,

            m_intake.startIntakeCommand,

            follow(follower,intake()),
            waitMs(2000),
            follow(follower,intakeToShoot()),

            lookHiveRaisedCommand()


            // Shoot Pollen
//            m_pollenServo.shootPollenCommand,
//            waitMs(6000),
//
//            // Close Pollen
//            m_pollenServo.closePollenCommand,
//
//            m_intake.stopIntakeCommand,
//            follow(follower,park()),


            // Drive to parking position
            //follow(follower, shootToPark())

        );
    }

    // =====================================
    // TELEMETRY
    // =====================================

    private void updateTelemetry() {

        telemetry.addData("Distance", m_distanceSensor.getDistance());

        telemetry.addData(
            "Actual Vel", m_flywheel.getCurrentVelocity()
        );
        telemetry.addData(
            "Target Vel", m_flywheel.getTargetVelocity()
        );
        telemetry.addData(
            "Velocity Error", m_flywheel.getError()
        );


        telemetry.addLine("-------------------");


        Pose currentPose = follower.pose();

        telemetry.addData("X", currentPose.x());
        telemetry.addData("Y", currentPose.y());

        telemetry.addData(
            "Heading",
            Math.toDegrees(currentPose.heading())
        );

        telemetry.addData("Pedro Mode", follower.mode());
        telemetry.addData("Following", follower.following());
        telemetry.addData("Busy", follower.isBusy());

        telemetry.addData(
            "Path Completion",
            follower.completion()
        );

        telemetry.update();

        panels.addData("cur vel", m_flywheel.getCurrentVelocity());
        panels.addData("set vel", m_flywheel.getTargetVelocity());
        panels.addData("0", 0);

        panels.update(telemetry);
    }



}

