package org.firstinspires.ftc.teamcode.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

@Autonomous(name = "TipAuto", group = "Autonomous")
public class TipAuto extends LinearOpMode {

    private DcMotorEx frontLeft, frontRight, backLeft, backRight;
    private DcMotorEx flywheel;
    private DcMotor intake, buffer;
    private Servo turret;

    private DcMotorEx[] motors;

    private static final double SHOOTER_VELOCITY = 1450.0;
    private static final double INTAKE_POWER = -1.0;
    private static final double BUFFER_POWER = -1.0;
    private static final double TURRET_CENTER = 0.5;

    private static final double TICKS_PER_REV = 537.7;
    private static final double GEAR_RATIO = 1.0;
    private static final double WHEEL_DIAMETER = 104.0 / 25.4;

    private static final double TICKS_PER_INCH =
            (TICKS_PER_REV * GEAR_RATIO) /
                    (Math.PI * WHEEL_DIAMETER);

    private static final double STRAFE_MULTIPLIER = 1.0;

    private static final double TRACK_WIDTH = 14.0;
    private static final double WHEEL_BASE = 14.0;
    private static final double TURN_MULTIPLIER = 1.0;

    private static final double DRIVE_POWER = 0.70;
    private static final double TURN_POWER = 0.50;
    private static final double MIN_POWER = 0.20;
    private static final double HOLD_POWER = 0.20;

    private static final double FRONT_LEFT_MULTIPLIER = 1.00;
    private static final double FRONT_RIGHT_MULTIPLIER = 1.00;
    private static final double BACK_LEFT_MULTIPLIER = 1.00;
    private static final double BACK_RIGHT_MULTIPLIER = 1.00;

    private static final double[] MOTOR_MULTIPLIERS = {
            FRONT_LEFT_MULTIPLIER,
            FRONT_RIGHT_MULTIPLIER,
            BACK_LEFT_MULTIPLIER,
            BACK_RIGHT_MULTIPLIER
    };

    private static final double SYNC_GAIN = 0.8;
    private static final double DECEL_DISTANCE = 6.0;

    private static final int POSITION_TOLERANCE = 15;
    private static final int TURN_TOLERANCE = 4;
    private static final int MIN_ENCODER_MOVEMENT = 3;

    private static final double STALL_TIMEOUT = 1.5;
    private static final double TIMEOUT = 8.0;

    private final ElapsedTime timer = new ElapsedTime();

    private int movementNumber = 0;
    private int incompleteMovements = 0;

    private String lastFault = "None";

    @Override
    public void runOpMode() {

        frontLeft = hardwareMap.get(DcMotorEx.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotorEx.class, "frontRight");
        backLeft = hardwareMap.get(DcMotorEx.class, "backLeft");
        backRight = hardwareMap.get(DcMotorEx.class, "backRight");

        intake = hardwareMap.get(DcMotor.class, "intake");
        buffer = hardwareMap.get(DcMotor.class, "buffer");
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        turret = hardwareMap.get(Servo.class, "turret");

        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        flywheel.setDirection(DcMotor.Direction.FORWARD);
        intake.setDirection(DcMotor.Direction.REVERSE);
        buffer.setDirection(DcMotor.Direction.FORWARD);

        flywheel.setPower(0);
        intake.setPower(0);
        buffer.setPower(0);

        flywheel.setZeroPowerBehavior(
                DcMotor.ZeroPowerBehavior.FLOAT
        );

        intake.setZeroPowerBehavior(
                DcMotor.ZeroPowerBehavior.BRAKE
        );

        buffer.setZeroPowerBehavior(
                DcMotor.ZeroPowerBehavior.BRAKE
        );

        flywheel.setMode(
                DcMotor.RunMode.RUN_USING_ENCODER
        );

        flywheel.setVelocityPIDFCoefficients(
                49.0, 0.0, 0.0, 13.0
        );

        flywheel.setVelocity(0);

        intake.setMode(
                DcMotor.RunMode.RUN_WITHOUT_ENCODER
        );

        buffer.setMode(
                DcMotor.RunMode.RUN_WITHOUT_ENCODER
        );

        turret.setPosition(TURRET_CENTER);

        motors = new DcMotorEx[]{
                frontLeft,
                frontRight,
                backLeft,
                backRight
        };

        for (DcMotorEx motor : motors) {

            motor.setPower(0);

            motor.setZeroPowerBehavior(
                    DcMotor.ZeroPowerBehavior.BRAKE
            );

            motor.setMode(
                    DcMotor.RunMode.STOP_AND_RESET_ENCODER
            );

            motor.setMode(
                    DcMotor.RunMode.RUN_USING_ENCODER
            );

            motor.setTargetPositionTolerance(
                    POSITION_TOLERANCE
            );
        }

        telemetry.addData("Status", "Initialized");
        telemetry.addData("Ticks Per Inch", TICKS_PER_INCH);
        telemetry.addData("Shooter", "OFF");
        telemetry.addData("Intake", "OFF");
        telemetry.addData("Buffer", "OFF");
        telemetry.addData("Turret Position", TURRET_CENTER);
        telemetry.update();

        waitForStart();

        if (isStopRequested()) {
            return;
        }

        try {

            turnRight(12);

            if (!opModeIsActive()) {
                return;
            }

            flywheel.setVelocity(SHOOTER_VELOCITY);

            telemetry.addData("Status", "Shooter Spinning Up");
            telemetry.update();

            sleep(4000);

            if (!opModeIsActive()) {
                return;
            }

            intake.setPower(INTAKE_POWER);

            telemetry.addData("Status", "Intake Activated");
            telemetry.update();

            sleep(2000);

            if (!opModeIsActive()) {
                return;
            }

            buffer.setPower(BUFFER_POWER);

            telemetry.addData("Status", "Buffer Activated");
            telemetry.update();

            sleep(3000);

            if (!opModeIsActive()) {
                return;
            }

            strafeLeft(21);

            sleep(1000);

            turnRight(20);

            sleep(1000);

            forward(20);
            sleep(200);
            turnRight(32.0 / 3.0);
            sleep(200);

            forward(20);
            sleep(200);
            turnRight(32.0 / 3.0);
            sleep(200);

            forward(20);
            sleep(200);
            turnRight(32.0 / 3.0);

            sleep(1000);

            strafeLeft(10);

        } finally {
            stopMechanisms();
            stopDrive();
        }

        while (opModeIsActive()) {

            telemetry.addData("Status", "Sequence Finished");
            telemetry.addData("Movements Attempted", movementNumber);
            telemetry.addData("Incomplete Movements", incompleteMovements);
            telemetry.addData("Last Fault", lastFault);
            telemetry.addData("Shooter", "OFF");
            telemetry.addData("Intake", "OFF");
            telemetry.addData("Buffer", "OFF");
            telemetry.addData("Turret Position", turret.getPosition());

            telemetry.update();

            sleep(50);
        }
    }

    private void forward(double inches) {

        move("Forward",
                -inches,
                -inches,
                -inches,
                -inches,
                DRIVE_POWER,
                POSITION_TOLERANCE);
    }

    private void backward(double inches) {

        move("Backward",
                inches,
                inches,
                inches,
                inches,
                DRIVE_POWER,
                POSITION_TOLERANCE);
    }

    private void strafeLeft(double inches) {

        double distance = inches * STRAFE_MULTIPLIER;

        move("Strafe Left",
                distance,
                -distance,
                -distance,
                distance,
                DRIVE_POWER,
                POSITION_TOLERANCE);
    }

    private void strafeRight(double inches) {

        double distance = inches * STRAFE_MULTIPLIER;

        move("Strafe Right",
                -distance,
                distance,
                distance,
                -distance,
                DRIVE_POWER,
                POSITION_TOLERANCE);
    }

    private void turnRight(double degrees) {

        double distance = Math.toRadians(degrees)
                * (TRACK_WIDTH + WHEEL_BASE) / 2.0
                * TURN_MULTIPLIER;

        move("Turn Right " + degrees + " Degrees",
                -distance,
                distance,
                -distance,
                distance,
                TURN_POWER,
                TURN_TOLERANCE);
    }

    private void turnLeft(double degrees) {

        double distance = Math.toRadians(degrees)
                * (TRACK_WIDTH + WHEEL_BASE) / 2.0
                * TURN_MULTIPLIER;

        move("Turn Left " + degrees + " Degrees",
                distance,
                -distance,
                distance,
                -distance,
                TURN_POWER,
                TURN_TOLERANCE);
    }

    private void move(String movement,
                      double fl,
                      double fr,
                      double bl,
                      double br,
                      double maxPower,
                      int tolerance) {

        if (!opModeIsActive()) {
            return;
        }

        movementNumber++;

        double[] distances = {fl, fr, bl, br};

        String[] motorNames = {
                "Front Left",
                "Front Right",
                "Back Left",
                "Back Right"
        };

        int[] startPositions = new int[4];
        int[] targets = new int[4];
        int[] totalTicks = new int[4];
        int[] errors = new int[4];
        int[] previousErrors = new int[4];

        double[] progress = new double[4];
        double[] lastProgressTime = new double[4];

        for (int i = 0; i < motors.length; i++) {

            motors[i].setPower(0);

            motors[i].setTargetPositionTolerance(tolerance);

            startPositions[i] = motors[i].getCurrentPosition();

            int movementTicks = inchesToTicks(distances[i]);

            targets[i] = startPositions[i] + movementTicks;

            totalTicks[i] = Math.abs(movementTicks);

            previousErrors[i] = totalTicks[i];

            motors[i].setTargetPosition(targets[i]);

            motors[i].setMode(
                    DcMotor.RunMode.RUN_TO_POSITION
            );
        }

        timer.reset();

        for (int i = 0; i < motors.length; i++) {

            lastProgressTime[i] = timer.seconds();

            motors[i].setPower(
                    maxPower * MOTOR_MULTIPLIERS[i]
            );
        }

        if (movementNumber == 2) {
            stopMechanisms();
        }

        boolean completed = false;
        String fault = null;

        while (opModeIsActive()
                && timer.seconds() < TIMEOUT) {

            completed = true;

            double averageProgress = 0;
            int maximumError = 0;

            for (int i = 0; i < motors.length; i++) {

                int currentPosition =
                        motors[i].getCurrentPosition();

                errors[i] = Math.abs(
                        targets[i] - currentPosition
                );

                progress[i] = totalTicks[i] == 0
                        ? 1.0
                        : Range.clip(
                        1.0 - (double) errors[i] / totalTicks[i],
                        0.0,
                        1.0
                );

                averageProgress += progress[i];

                maximumError = Math.max(
                        maximumError,
                        errors[i]
                );

                if (errors[i] > tolerance) {
                    completed = false;
                }
            }

            averageProgress /= motors.length;

            if (completed) {
                break;
            }

            double remainingInches =
                    maximumError / TICKS_PER_INCH;

            double basePower = maxPower;

            if (remainingInches < DECEL_DISTANCE) {

                basePower = Range.clip(
                        maxPower *
                                remainingInches / DECEL_DISTANCE,
                        MIN_POWER,
                        maxPower
                );
            }

            for (int i = 0; i < motors.length; i++) {

                if (errors[i] <= tolerance) {

                    motors[i].setPower(
                            HOLD_POWER * MOTOR_MULTIPLIERS[i]
                    );

                    lastProgressTime[i] = timer.seconds();

                    previousErrors[i] = errors[i];

                } else {

                    double correction = SYNC_GAIN *
                            (averageProgress - progress[i]);

                    double adjustedPower = Range.clip(
                            basePower + correction,
                            MIN_POWER,
                            maxPower
                    );

                    motors[i].setPower(
                            adjustedPower * MOTOR_MULTIPLIERS[i]
                    );

                    if (previousErrors[i] - errors[i]
                            >= MIN_ENCODER_MOVEMENT) {

                        previousErrors[i] = errors[i];

                        lastProgressTime[i] = timer.seconds();
                    }

                    if (timer.seconds() - lastProgressTime[i]
                            >= STALL_TIMEOUT) {

                        fault = motorNames[i]
                                + " stalled during " + movement;

                        break;
                    }
                }

                telemetry.addData(
                        motorNames[i],
                        "%d / %d | Power: %.3f | Progress: %.1f%%",
                        motors[i].getCurrentPosition(),
                        targets[i],
                        motors[i].getPower(),
                        progress[i] * 100
                );
            }

            telemetry.addData("Movement Number", movementNumber);
            telemetry.addData("Movement", movement);
            telemetry.addData("Remaining Inches", remainingInches);

            telemetry.addData(
                    "Shooter Target Velocity",
                    0.0
            );

            telemetry.addData(
                    "Shooter Actual Velocity",
                    flywheel.getVelocity()
            );

            telemetry.addData("Intake Power", intake.getPower());
            telemetry.addData("Buffer Power", buffer.getPower());
            telemetry.addData("Turret Position", turret.getPosition());

            telemetry.update();

            if (fault != null) {
                break;
            }

            idle();
        }

        stopDrive();

        if (!completed) {

            incompleteMovements++;

            lastFault = fault != null
                    ? fault
                    : movement + " timed out or interrupted";
        }

        telemetry.addData("Movement", movement);

        telemetry.addData(
                "Result",
                completed ? "Completed" : "Incomplete"
        );

        telemetry.addData("Last Fault", lastFault);
        telemetry.update();
    }

    private int inchesToTicks(double inches) {

        return (int) Math.round(
                inches * TICKS_PER_INCH
        );
    }

    private void stopDrive() {

        for (DcMotorEx motor : motors) {
            motor.setPower(0);
        }

        for (DcMotorEx motor : motors) {

            motor.setMode(
                    DcMotor.RunMode.RUN_USING_ENCODER
            );

            motor.setPower(0);
        }
    }

    private void stopMechanisms() {

        buffer.setPower(0);
        intake.setPower(0);
        flywheel.setVelocity(0);
        flywheel.setPower(0);
    }
}
