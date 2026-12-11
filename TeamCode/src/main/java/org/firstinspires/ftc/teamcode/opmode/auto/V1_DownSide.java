
package org.firstinspires.ftc.teamcode.opmode.auto;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import static org.firstinspires.ftc.teamcode.opmode.auto.BlackboardConsts.InitState.INIT_SELECT_BLUE;
import static org.firstinspires.ftc.teamcode.opmode.auto.BlackboardConsts.InitState.INIT_SELECT_RED;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.V1.V1_TeleOp;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.DistanceSensorSS;
import org.firstinspires.ftc.teamcode.subsystems.Flywheel;
import org.firstinspires.ftc.teamcode.subsystems.IntakeHW;
import org.firstinspires.ftc.teamcode.subsystems.LimelightHW;
import org.firstinspires.ftc.teamcode.subsystems.NectarTriggerHW;
import org.firstinspires.ftc.teamcode.subsystems.PollenTriggerHW;

@Autonomous(name = "V1_HIVE_DOWN", group = "Auto")
public class V1_DownSide extends OpMode {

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

    public static final class BlackboardKeys {

        public static final String ALLIANCE_KEY = "alliance";
        public static final String START_POSITION = "startPosition";

        private BlackboardKeys() {}
    }


    public BlackboardConsts.AllianceColor m_AllianceColor = BlackboardConsts.AllianceColor.UNKNOWN;
    public BlackboardConsts.InitState initState = BlackboardConsts.InitState.INIT_WAIT_FOR_ALLIANCE;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // =====================================
    // AUTONOMOUS POSES
    // =====================================

    private final Pose startPose = poseFactory.of(62, 132.75, 90);
    //poseFactory.of(56, 9, 90);
    private final Pose shootPose =  poseFactory.of(62, 123.5, 90); //
    private final Pose intake = poseFactory.of(5.0664, 11.6385, 190);
    private final Pose intakeControl1 = poseFactory.of(43.7845, 9.194, 0);
    private final Pose park = poseFactory.of(11.2487, 98.7113, 270);
    private final Pose parkControl1 = poseFactory.of(8.5918, 36.9105, 270);

    private final Pose inlinetoparkControl1 = poseFactory.of(14.3654, 2.0706, 0);

    private final Pose inlinetopark = poseFactory.of(10.7581, 60.0397, 270);
    private final Pose parkonright = poseFactory.of(10, 120.603, 0);
    private final Pose parkonrightControl1 = poseFactory.of(42.7294, 91.5199, 0);
    private final Pose parkonrightControl2 = poseFactory.of(30.0868, 123.4147, 0);
    private final Pose parkonleft = poseFactory.of(13.7581, 95.0397, 270);

    public boolean m_isRed = true;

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
        switch (initState) {

            case INIT_WAIT_FOR_ALLIANCE:

                telemetry.addLine("Select Alliance");
                telemetry.addLine("");
                telemetry.addLine("Press X = BLUE");
                telemetry.addLine("Press B = RED");

                if (gamepad1.xWasPressed())
                {
                    m_AllianceColor = BlackboardConsts.AllianceColor.BLUE;
                    blackboard.put(BlackboardKeys.ALLIANCE_KEY,m_AllianceColor);
                    initState = BlackboardConsts.InitState.INIT_SELECT_BLUE;
                    //m_led.blue();
                }
                else if (gamepad1.bWasPressed())
                {
                    m_AllianceColor = BlackboardConsts.AllianceColor.RED;
                    blackboard.put(BlackboardKeys.ALLIANCE_KEY,m_AllianceColor);
                    initState = INIT_SELECT_RED;
                    //m_led.red();
                    //telemetry.addData("Alliance", initState);
                }
                break;
            case INIT_SELECT_BLUE:
                telemetry.log().add("BLUE WAS SELECTED!");
                telemetry.speak("BLUE is selected.");
                m_isRed = false;
                m_limelight3A.setIsRed(m_isRed);
                initState = BlackboardConsts.InitState.INIT_READY;
                break;
            case INIT_SELECT_RED:
                telemetry.log().add("RED WAS SELECTED!");
                telemetry.speak("RED is selected.");
                m_isRed = true;
                m_limelight3A.setIsRed(m_isRed);
                initState = BlackboardConsts.InitState.INIT_READY;
                break;
            case INIT_READY:

                telemetry.addLine("Robot Ready!");
                telemetry.addLine("Press Y to reselect color.");

                //telemetry.addData("Alliance", blackboard.alliance);

                telemetry.addLine("");
                telemetry.addLine("Press START to begin.");

                if (gamepad1.yWasPressed())
                {
                    initState = BlackboardConsts.InitState.INIT_WAIT_FOR_ALLIANCE;
                }
                break;
        }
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

        m_flywheel.setVelocity(1360);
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

        blackboard.put(V1_TeleOp.BlackboardKeys.ALLIANCE_KEY,m_AllianceColor);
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
        return Paths.curve(inlinetopark, parkonrightControl1, parkonrightControl2, parkonright).reverseTangent();
    }

    public Path parkonleft() {
        return Paths.line(inlinetopark, parkonleft).tangent();
    }

    public Path backsidePark() {
        return Paths.line(shootPose, parkonright).reverseTangent();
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
            follow(follower, inlinetopark()),
            smartParkCommand()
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
            () -> m_distanceSensor.getSavedValue() < 20,
            follow(follower, parkonright()),
            follow(follower, parkonleft())
        );
    }

    public Command waitForHiveTip()
    {
        return sequential(
            race(
                waitMs(20000),
                sequential(
                    waitUntil(() -> m_limelight3A.isHiveRaised()),
                    waitMs(3000),
                    waitUntil(() -> m_flywheel.isFlywheelReady()),
                    m_pollenServo.shootPollenCommand,
                    waitMs(4000)

                )

            )

        );



//        return Commands.waitUntil(() -> m_limelight3A.isHiveRaised())
//            .withTimeout(20.0)
//            .andThen(
//                m_pollenServo.shootPollenCommand
//            );
//
//
////        return sequential(
////
////            waitUntil(() -> m_limelight3A.isHiveRaised()),
////            m_pollenServo.shootPollenCommand
////
////        ).withTimeout(20.000);
    }

    private Command autoRoutine() {

        return sequential(

            m_flywheel.setVelocityCommand,

            // Drive to shooting position
            follow(follower, startToShoot()),

            waitForHiveTip(),
            m_pollenServo.closePollenCommand,
            follow(follower, backsidePark())

//            // Wait for shooter readiness
//            waitUntil(() -> m_flywheel.isFlywheelReady()),
//
//            // Shoot Pollen
//            m_pollenServo.shootPollenCommand,
//          waitMs(4000),
//
//            // Close Pollen
//            m_pollenServo.closePollenCommand

//            m_intake.startIntakeCommand,
//
//            follow(follower,intake()),
//            waitMs(2000),
//            follow(follower,intakeToShoot()),
//
//            lookHiveRaisedCommand()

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

