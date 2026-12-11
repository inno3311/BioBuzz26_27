package org.firstinspires.ftc.teamcode.V1;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.api.PoseFactory;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.billbot.DriveBaseHW;
import org.firstinspires.ftc.teamcode.opmode.auto.BlackboardConsts;
import org.firstinspires.ftc.teamcode.opmode.auto.V1First;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Flywheel;
import org.firstinspires.ftc.teamcode.subsystems.IntakeHW;
import org.firstinspires.ftc.teamcode.subsystems.LimelightHW;
import org.firstinspires.ftc.teamcode.subsystems.NectarTriggerHW;
import org.firstinspires.ftc.teamcode.subsystems.PollenTriggerHW;
import org.firstinspires.ftc.teamcode.subsystems.ledHW;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;

@TeleOp(name = "V1_TeleOp")
public class V1_TeleOp extends OpMode {

    public static final class BlackboardKeys {

        public static final String ALLIANCE_KEY = "alliance";
        public static final String START_POSITION = "startPosition";

        private BlackboardKeys() {}
    }

    private boolean m_isRed = true;

    //Used to indicate which team color you are on.
    public BlackboardConsts.AllianceColor m_AllianceColor = BlackboardConsts.AllianceColor.UNKNOWN;

    private static final double JOYSTICK_DEADBAND = 0.15;

    public Pose m_startingPos;

    private DriveBaseHW m_driveBase;

    private Follower m_follower;

    Flywheel m_flywheel;

    IntakeHW m_intake;

    PollenTriggerHW m_pollenServo;

    NectarTriggerHW m_nectarServo;

    LimelightHW m_limelight3A;

    ledHW m_ledHW;
    TelemetryManager panels;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose rightPollenShootPose =
        poseFactory.of(51, 17.75, 270);

    private final Pose leftPollenShootPose =
        poseFactory.of(56.75, 123.5, 90);

    private final Pose rightNectarShootPose =
        poseFactory.of(54, 20.75, 270);

    private final Pose leftNectarShootPose =
        poseFactory.of(50.75, 120.5, 90);

    private Pose currentRightShootPos = rightPollenShootPose;
    private Pose currentLeftShootPos = leftPollenShootPose;



    private boolean m_isAutoMode = false;

    private boolean m_PollenBeingFired = true;

    @Override
    public void init() {

        //fetch the stored alliance color.  (In this case it will be unknown)
        if (blackboard.containsKey(BlackboardKeys.ALLIANCE_KEY))
        {
            m_AllianceColor =
                (BlackboardConsts.AllianceColor) blackboard.get(BlackboardKeys.ALLIANCE_KEY);
        }
        if (m_AllianceColor == BlackboardConsts.AllianceColor.BLUE)
            m_isRed = false;

        m_follower = Constants.create(hardwareMap);

        m_flywheel = new Flywheel(this.hardwareMap, "flywheel");
        m_intake = new IntakeHW(this, "intake");

        m_pollenServo = new PollenTriggerHW(this, "pollenServo");
        m_nectarServo = new NectarTriggerHW(this, "nectarServo");

        m_limelight3A = new LimelightHW(this, "limelight",m_isRed);

        m_ledHW = new ledHW(this,"led");
        m_ledHW.blue();

        panels = PanelsTelemetry.INSTANCE.getTelemetry();

        if (blackboard.containsKey(BlackboardKeys.START_POSITION)){
            m_startingPos = (Pose) blackboard.get(BlackboardKeys.START_POSITION);
            telemetry.log().add("Blackboard loaded Pose: ", m_startingPos.toString());
            m_follower.setPose(m_startingPos);
        }
    }

    @Override
    public void init_loop() {


        telemetry.update();
    }

    public Command driveTo(Pose destination) {

        Pose start = m_follower.pose();

        Path path = line(start, destination)
            .linear(start, destination);

        return follow(m_follower, path);
    }


    @Override
    public void loop()
    {



//        telemetry.addData("Path Busy", follower.isBusy());
//        telemetry.addData("X", follower.pose().x());
//        telemetry.addData("Y", follower.pose().y());
//        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.update();

//        if (gamepad2.rightBumperWasPressed())
//        {
//            m_flywheel.increase_power();
//        }
//        else if (gamepad2.leftBumperWasPressed())
//        {
//            m_flywheel.decrease_power();
//        }

//        telemetry.addData("flywheelPower", m_flywheel.getPower());

        if (gamepad1.right_trigger > 0.1)
        {
            m_intake.intake();
        }
        else if (gamepad1.left_trigger > 0.1)
        {
            m_intake.eject();
        }
        else if (gamepad1.left_trigger <= 0.1)
        {
            m_intake.stop();
        }
        else if (gamepad1.right_trigger <= 0.1)
        {
            m_intake.stop();
        }

        //telemetry.addData("intakePower", m_intake.getPower());

        if (gamepad1.backWasPressed())
        {
            Pose resetPos = poseFactory.of(4.5,9.5,270);
            m_follower.setPose(resetPos);
        }

        if (gamepad1.dpadUpWasPressed())
        {
            Pose currentPos = m_follower.pose();
        }

        if (m_isAutoMode) {
            //nothing here
        }
        else
        {
            m_follower.manual(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x
            );
        }

        m_follower.update();
        Scheduler.execute();

        //telemetry.update();


        //Will update the voltage values every loop.
        m_flywheel.updateVoltageCompensation();

        //start and stop flywheel.
        if (gamepad2.a)
        {
            m_flywheel.applyPIDF();
            m_flywheel.setVelocity(Flywheel.FlyWheelConfigurables.setVel);
        }
        else if (gamepad2.x)
        {
            m_flywheel.stop();
        }

        //Adjust speed of flywheel
        if (gamepad2.dpadUpWasPressed())
        {
            m_flywheel.increaseVelocity();
        }
        else if (gamepad2.dpadDownWasPressed())
        {
            m_flywheel.decreaseVelocity();
        }


//        if (gamepad1.dpadUpWasPressed())
//        {
//            m_nectarServo.increase();
//        }
//        else if (gamepad1.dpadDownWasPressed())
//        {
//            m_nectarServo.decrease();
//        }

        //Pollen launch
        if (gamepad1.y) {
            m_pollenServo.open();
        }
        else {
            m_pollenServo.close();
        }

        //Nectar launch
        if (gamepad1.b) {
            m_nectarServo.open();
        }
        else {
            m_nectarServo.close();
        }

        //Sets the shooting positions (left and right) for Pollen
        if (gamepad1.right_bumper || gamepad2.right_bumper) {
            m_PollenBeingFired = true;

            currentRightShootPos = rightPollenShootPose;
            currentLeftShootPos = leftPollenShootPose;
        }

        //Sets the shooting positions (left and right) for Nectar
        if (gamepad1.left_bumper || gamepad2.left_bumper) {
            m_PollenBeingFired = false;

            currentRightShootPos = rightNectarShootPose;
            currentLeftShootPos = leftNectarShootPose;
        }


        //Visually shows the speed of the flywheel whe trying to prepare for Pollen

        if (m_PollenBeingFired)
        {
            if (m_flywheel.getCurrentVelocity() <= 1320 && m_flywheel.getCurrentVelocity() >= 1280)
            {
                m_ledHW.green();
            }
            else if (m_flywheel.getCurrentVelocity() > 1320)
            {
                m_ledHW.red();
            }
            else if (m_flywheel.getCurrentVelocity() < 1280 && m_flywheel.getCurrentVelocity() > 1000)
            {
                m_ledHW.blue();
            }
            else
            {
                m_ledHW.off();
            }
        }
        else
        {
            if (m_flywheel.getCurrentVelocity() <= 1420 && m_flywheel.getCurrentVelocity() >= 1380)
            {
                m_ledHW.green();
            }
            else if (m_flywheel.getCurrentVelocity() > 1420)
            {
                m_ledHW.red();
            }
            else if (m_flywheel.getCurrentVelocity() < 1380 && m_flywheel.getCurrentVelocity() > 1000)
            {
                m_ledHW.blue();
            }
            else
            {
                m_ledHW.off();
            }
        }


        //Goes to right shooting position
        if (gamepad1.dpadRightWasPressed()) {
            schedule(driveTo(currentRightShootPos));
            driveTo(currentRightShootPos);
            m_isAutoMode = true;
        }

        //Goes to left shooting position
        if (gamepad1.dpadLeftWasPressed()) {
            schedule(driveTo( currentLeftShootPos));
            driveTo(currentLeftShootPos);
            m_isAutoMode = true;
        }

        // Check for meaningful joystick input
        boolean driverInput =
            Math.abs(gamepad1.left_stick_y) > JOYSTICK_DEADBAND ||
                Math.abs(gamepad1.left_stick_x) > JOYSTICK_DEADBAND ||
                Math.abs(gamepad1.right_stick_x) > JOYSTICK_DEADBAND;

        if (gamepad1.dpadDownWasPressed() || driverInput) {
            m_isAutoMode = false;
        }

        telemetry.addData("Power level", m_flywheel.getPower());

        telemetry.addData("Actual Vel", m_flywheel.getCurrentVelocity());

        telemetry.addData("Target Vel", m_flywheel.getTargetVelocity());

        telemetry.addData("Velocity Error", m_flywheel.getError());


        telemetry.addLine("-------------------");


        Pose currentPose = m_follower.pose();

        telemetry.addData("X", currentPose.x());
        telemetry.addData("Y", currentPose.y());

        telemetry.addData(
            "Heading",
            Math.toDegrees(currentPose.heading())
        );

        //telemetry.update();

        //telemetry.addData("CurPos Pollen trigger", m_pollenServo.getCurrentPos());
        //telemetry.addData("CurPos Nectar trigger", m_nectarServo.getCurrentPos());

        //telemetry.addData("currentVoltage", m_flywheel.getVoltage());

        panels.addData("Cur vel", m_flywheel.getCurrentVelocity());
        panels.addData("Set vel", m_flywheel.getTargetVelocity());
        panels.addData("0", 0);

        panels.update(telemetry);

//        telemetry.addData("Left Side Up", m_limelight3A.isLeftSideUp());
//        telemetry.addData("Right Side Up", m_limelight3A.isRightSideUp());

//        telemetry.addData("isRedTagVisible", m_limelight3A.isRedTagVisible());

    }
}
