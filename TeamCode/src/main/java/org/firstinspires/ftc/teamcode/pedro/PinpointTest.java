package org.firstinspires.ftc.teamcode.pedro;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(name = "Pinpoint Test")
public class PinpointTest extends LinearOpMode {

    @Override
    public void runOpMode() {

        GoBildaPinpointDriver pinpoint =
                hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        pinpoint.setEncoderResolution(
                GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD
        );

        pinpoint.setOffsets(
                -4.948160967488928,
                0.7275399636095903,
                DistanceUnit.INCH
        );

        pinpoint.setEncoderDirections(
                GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.REVERSED
        );

        pinpoint.resetPosAndIMU();

        telemetry.addLine("Keep robot stationary until START.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            pinpoint.update();

            telemetry.addData("Status", pinpoint.getDeviceStatus());

            telemetry.addData("X Position", "%.3f",
                    pinpoint.getPosX(DistanceUnit.INCH));

            telemetry.addData("Y Position", "%.3f",
                    pinpoint.getPosY(DistanceUnit.INCH));

            telemetry.addData("Heading", "%.3f",
                    pinpoint.getHeading(AngleUnit.DEGREES));

            telemetry.addData("X Encoder", pinpoint.getEncoderX());
            telemetry.addData("Y Encoder", pinpoint.getEncoderY());

            telemetry.addData("X Velocity",
                    pinpoint.getVelX(DistanceUnit.INCH));

            telemetry.addData("Y Velocity",
                    pinpoint.getVelY(DistanceUnit.INCH));

            telemetry.update();

            idle();
        }
    }
}