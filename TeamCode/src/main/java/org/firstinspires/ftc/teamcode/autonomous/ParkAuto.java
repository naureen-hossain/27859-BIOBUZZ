package org.firstinspires.ftc.teamcode.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name = "ParkAuto", group = "Autonomous")
public class ParkAuto extends LinearOpMode {

    private DcMotor frontLeft, frontRight, backLeft, backRight;
    private DcMotor[] motors;

    private static final double TICKS_PER_REV = 537.7;
    private static final double GEAR_RATIO = 1.0;
    private static final double WHEEL_DIAMETER = 104.0 / 25.4;

    private static final double TICKS_PER_INCH =
            (TICKS_PER_REV * GEAR_RATIO) /
                    (Math.PI * WHEEL_DIAMETER);

    private static final double STRAFE_MULTIPLIER = 1.0;
    private static final double DRIVE_POWER = 0.35;
    private static final double TIMEOUT = 10.0;

    private static final int POSITION_TOLERANCE = 10;
    private static final int MIN_ENCODER_MOVEMENT = 3;
    private static final double STALL_TIMEOUT = 0.5;

    private final ElapsedTime timer = new ElapsedTime();

    @Override
    public void runOpMode() {

        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        motors = new DcMotor[]{
                frontLeft,
                frontRight,
                backLeft,
                backRight
        };

        for (DcMotor motor : motors) {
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
        }

        telemetry.addData("Status", "Initialized");
        telemetry.addData("Ticks Per Inch", TICKS_PER_INCH);
        telemetry.update();

        waitForStart();

        if (isStopRequested()) {
            return;
        }

        try {

            strafeRight(12);

        } finally {
            stopDrive();
        }

        telemetry.addData("Status", "Autonomous Ended");
        telemetry.update();
    }

    private void forward(double inches) {
        move(-inches, -inches, -inches, -inches);
    }

    private void backward(double inches) {
        move(inches, inches, inches, inches);
    }

    private void strafeLeft(double inches) {
        double distance = inches * STRAFE_MULTIPLIER;
        move(distance, -distance, -distance, distance);
    }

    private void strafeRight(double inches) {
        double distance = inches * STRAFE_MULTIPLIER;
        move(-distance, distance, distance, -distance);
    }

    private void move(double fl, double fr, double bl, double br) {

        if (!opModeIsActive()) {
            return;
        }

        double[] distances = {fl, fr, bl, br};

        String[] motorNames = {
                "Front Left",
                "Front Right",
                "Back Left",
                "Back Right"
        };

        int[] targets = new int[4];
        int[] previousPositions = new int[4];
        double[] lastMovementTime = new double[4];
        boolean[] finished = new boolean[4];

        timer.reset();

        for (int i = 0; i < motors.length; i++) {

            previousPositions[i] = motors[i].getCurrentPosition();

            targets[i] = previousPositions[i]
                    + inchesToTicks(distances[i]);

            motors[i].setTargetPosition(targets[i]);
            motors[i].setMode(DcMotor.RunMode.RUN_TO_POSITION);
            motors[i].setPower(DRIVE_POWER);

            lastMovementTime[i] = timer.seconds();
        }

        boolean completed = false;
        String fault = null;

        while (opModeIsActive() && timer.seconds() < TIMEOUT) {

            completed = true;

            for (int i = 0; i < motors.length; i++) {

                int currentPosition = motors[i].getCurrentPosition();

                int error = Math.abs(
                        targets[i] - currentPosition
                );

                if (error <= POSITION_TOLERANCE) {
                    motors[i].setPower(0);
                    finished[i] = true;
                }

                if (!finished[i]) {

                    completed = false;

                    if (Math.abs(currentPosition
                            - previousPositions[i])
                            >= MIN_ENCODER_MOVEMENT) {

                        previousPositions[i] = currentPosition;
                        lastMovementTime[i] = timer.seconds();
                    }

                    if (timer.seconds() - lastMovementTime[i]
                            > STALL_TIMEOUT) {

                        fault = motorNames[i]
                                + " encoder stalled";
                        break;
                    }
                }

                telemetry.addData(
                        motorNames[i],
                        "%d / %d | %s",
                        currentPosition,
                        targets[i],
                        finished[i] ? "DONE" : "MOVING"
                );
            }

            telemetry.update();

            if (fault != null || completed) {
                break;
            }

            idle();
        }

        stopDrive();

        for (DcMotor motor : motors) {
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }

        if (fault != null) {
            telemetry.addData("Error", fault);
            telemetry.update();
            requestOpModeStop();

        } else if (!completed && opModeIsActive()) {
            telemetry.addData("Error", "Movement timed out.");
            telemetry.update();
            requestOpModeStop();
        }
    }

    private int inchesToTicks(double inches) {
        return (int) Math.round(inches * TICKS_PER_INCH);
    }

    private void stopDrive() {
        for (DcMotor motor : motors) {
            motor.setPower(0);
        }
    }
}