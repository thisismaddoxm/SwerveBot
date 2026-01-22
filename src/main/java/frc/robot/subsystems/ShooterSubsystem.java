package frc.robot.subsystems;

import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.ShooterConstants;

import java.util.HashMap;
import java.util.Map;

public class ShooterSubsystem extends SubsystemBase {

    // initialize objects

    // initialize motors
    private final SparkMax topShooterMotor;
    private final SparkMax bottomShooterMotor;
    private final SparkMax feederMotor;

    // initialize state variables
    private double feederWait = 0;

    Map<String, Double> shooterMotorPowers = new HashMap<>();

    public boolean shooting = false;
    public boolean feeding = false;
    public boolean shooterStop = false;

    // create starting method
    public ShooterSubsystem() {

        topShooterMotor = new SparkMax(ShooterConstants.ktopShooterMotorId, MotorType.kBrushless);
        bottomShooterMotor = new SparkMax(ShooterConstants.kbottomShooterMotorId, MotorType.kBrushless);
        feederMotor = new SparkMax(ShooterConstants.kfeederMotorId, MotorType.kBrushless);

        shooterMotorPowers.put("top", 0.0);
        shooterMotorPowers.put("bottom", 0.0);
        shooterMotorPowers.put("feeder", 0.0);

        stopShooterMotors();

    }

    // create other supplementery methods

    // create/define hard stop method
    public void stopShooterMotors() {
        shooterStop = true;
        shooting = false;
        feeding = false;
        shooterMotorPowerSet();

    }

    // create method to rearm shooter when stop button not pressed
    public void armShooterMotors() {
        shooterStop = false;
        shooterMotorPowerSet();
        feederWait = 0;
    }

    public void setShootSpeedAndRun() {
        // set shoot motors

        shooting = true;
        shooterMotorPowers.put("top", 1.0);
        shooterMotorPowers.put("bottom", 1.0);

        // set feeder motor speed after a delay
        if (feederWait >= ShooterConstants.kfeederDelayRunCycles) {
            feeding = true;
        } else {
            feeding = false;
        }
        feederWait++;

        shooterMotorPowerSet();
    }

    public void changeShootMode() {
        // needs at least two modes, pass and score, changes the motor powers
    }

    public void shooterMotorPowerSet() {
        if (shooting && !shooterStop) {
            topShooterMotor.set(shooterMotorPowers.get("top"));
            bottomShooterMotor.set(shooterMotorPowers.get("bottom"));
        } else { // the shooter boolean can start and stop shooter motor, but feeder can only be
                 // stopped
            topShooterMotor.set(0);
            bottomShooterMotor.set(0);
            feederMotor.set(0);
            feederWait = 0;
        }

        if (feeding && !shooterStop) { // seperate control for feeder as the feeder is on a delay
            feederMotor.set(shooterMotorPowers.get("feeder"));
        } else {
            feederMotor.set(0);
        }
    }
}
