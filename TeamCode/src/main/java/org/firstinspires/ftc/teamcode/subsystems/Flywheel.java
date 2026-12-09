
package org.firstinspires.ftc.teamcode.subsystems;

import static com.pedropathing.ivy.commands.Commands.instant;

import static java.lang.Math.abs;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.Range;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.configurables.annotations.Sorter;

public class Flywheel {

    private final DcMotorEx motor;

    private VoltageSensor controlHubVoltage;

    private double lastVoltage = 0.0;

    // PIDF tuning values - starting points, not final tuned values
//    private double p = 10.0;
//    private double i = 0.0;
//    private double d = 0.0;
//    private double f = 12.0;

    @Configurable
    public static class FlyWheelConfigurables {
        @Sorter(sort = 0)
        public static double p = 0.7;

        @Sorter(sort = 1)
        public static double i = 0.0001;

        @Sorter(sort = 2)
        public static double d = 0.0;

        @Sorter(sort = 3)
        public static double f = 15.7;

        //public static double setVel = 1340;
        public static double setVel = 1400;

        // New: Voltage at which we tuned the flywheel
        @Sorter(sort = 4)
        public static double nominalVoltage = 12.61;

        // NEW: Enable/disable automatic voltage compensation
        @Sorter(sort = 5)
        public static boolean voltageCompensationEnabled = true;
    }


    public Flywheel(HardwareMap hardwareMap, String motorName) {
        motor = hardwareMap.get(DcMotorEx.class, motorName);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motor.setDirection(DcMotorSimple.Direction.REVERSE);

        controlHubVoltage = hardwareMap.get(VoltageSensor.class, "Control Hub");

        applyPIDF();


    }

    public double getPower() {
       return motor.getPower();
    }



    // Set target speed in encoder ticks per second
    public void setVelocity(double ticksPerSecond) {
        Flywheel.FlyWheelConfigurables.setVel = Math.max(0, ticksPerSecond);
        motor.setVelocity(Flywheel.FlyWheelConfigurables.setVel);
    }


    //Sets the velocity, and also starts the motor (Example: set to 1000, starts the motor to get there)
    public void setVelocity() {
        motor.setVelocity(Flywheel.FlyWheelConfigurables.setVel);
    }

    // Set speed in RPM, assuming the encoder reports motor-shaft RPM
    public void setRPM(double rpm) {
        setVelocity(rpm * motor.getMotorType().getTicksPerRev() / 60.0);
    }

    public void stop() {
        //Flywheel.FlyWheelConfigurables.setVel = 0;
        motor.setVelocity(0);
    }

    // Update PIDF coefficients
    public void setPIDF(double p, double i, double d, double f) {
        FlyWheelConfigurables.p = p;
        FlyWheelConfigurables.i = i;
        FlyWheelConfigurables.d = d;
        FlyWheelConfigurables.f = f;
        applyPIDF();
    }

    //Calculates the voltage compensation values

    public double getCompensatedF() {

        double baseF = FlyWheelConfigurables.f;

        if (!FlyWheelConfigurables.voltageCompensationEnabled) {
            return baseF;
        }

        double currentVoltage = getVoltage();

        if (currentVoltage <= 1.0) {
            return baseF;
        }

        // Compensate F for battery voltage
        return baseF * (FlyWheelConfigurables.nominalVoltage / currentVoltage);

    }


    // Modified: Apply compensated F value instead of baseF
    public void applyPIDF() {

        double compensatedF = getCompensatedF();

        motor.setPIDFCoefficients(
            DcMotor.RunMode.RUN_USING_ENCODER,
            new PIDFCoefficients(
                FlyWheelConfigurables.p,
                FlyWheelConfigurables.i,
                FlyWheelConfigurables.d,
                compensatedF
            )
        );

        //Remembers last voltage
        lastVoltage = getVoltage();
    }


    // NEW: Periodically update F when battery voltage changes
    public void updateVoltageCompensation() {

        if (!FlyWheelConfigurables.voltageCompensationEnabled) {
            return;
        }

        double currentVoltage = getVoltage();

        if (currentVoltage <= 1.0) {
            return;
        }

        // Only updates if voltage changes by more than 0.1V
        if (abs(currentVoltage - lastVoltage) > 0.1) {
            applyPIDF();
        }
    }



    public double getTargetVelocity() {
        return Flywheel.FlyWheelConfigurables.setVel;
    }

    public double getCurrentVelocity() {
        return motor.getVelocity() * -1;
    }

    //Error of |motor velocity| minus |expected velocity|. Negative value means flywheel is too slow. Vice versa means too fast.
    public double getError() {
        return abs(motor.getVelocity()) - Flywheel.FlyWheelConfigurables.setVel;
    }

    public void increaseVelocity() {
        Flywheel.FlyWheelConfigurables.setVel += 20;
    }

    public void decreaseVelocity() {
        Flywheel.FlyWheelConfigurables.setVel -= 20;
    }

//    public void setPollenVelocity() {
//        Flywheel.FlyWheelConfigurables.setVel = 1400;
//    }
//
//    public void setNectarVelocity() {
//        Flywheel.FlyWheelConfigurables.setVel = 1480;
//    }

    public boolean isFlywheelReady() {
        double targetVelocity = getTargetVelocity();
        double currentVelocity = getCurrentVelocity();

        if (targetVelocity <= currentVelocity)
        {
            return true;
        }
        else
        {
            return false;
        }
    }

    public double getRPM() {
        return motor.getVelocity() * 60.0
            / motor.getMotorType().getTicksPerRev();
    }

    public double getTargetRPM() {
        return Flywheel.FlyWheelConfigurables.setVel * 60.0
            / motor.getMotorType().getTicksPerRev();
    }

    public double getVoltage() {
        double currentVoltage = controlHubVoltage.getVoltage();
        return currentVoltage;
    }

    // NEW: Get currently compensated F for telemetry
    public double getCompensatedFValue() {
        return getCompensatedF();
    }

//    public void setPIDP(double p) {
//        setPIDF(p, i, d, f);
//    }
//
//    public void setPIDI(double i) {
//        setPIDF(p, i, d, f);
//    }
//
//    public void setPIDD(double d) {
//        setPIDF(p, i, d, f);
//    }
//
//    public void setPIDFValue(double f) {
//        setPIDF(p, i, d, f);
//    }

    public void setPower(double power) {
        motor.setPower(Range.clip(power, 0.0, 1.0));
    }

    public void setReversed(boolean reversed) {
        motor.setDirection(
            reversed ? DcMotor.Direction.REVERSE
                : DcMotor.Direction.FORWARD
        );
    }

    /////////////////////////////////
    ///  Commands Functions
    /////////////////////////////////
    public Command setVelocityCommand = instant(this::setVelocity); //Sets velocity and starts flywheel
    public Command stopFlywheelCommand = instant(this::stop); //Stops flywheel
    public Command increaseFlywheelCommand = instant(this::increaseVelocity); //Increases speed by 50 ticks per second
    public Command decreaseFlywheelCommand = instant(this::decreaseVelocity); //Decreases speed by 50 ticks per second
    public Command getTargetVelocityCommand = instant(this::getTargetVelocity); //Gets value of expected velocity
    public Command getCurrentVelocityCommand = instant(this::getCurrentVelocity); //Gets value of actual velocity
    public Command flywheelReadiness = instant(this::isFlywheelReady); //Outputs boolean value. Tells whether the flywheel is up to speed or not
}
