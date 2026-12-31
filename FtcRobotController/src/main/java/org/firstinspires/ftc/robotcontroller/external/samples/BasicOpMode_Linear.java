/* Copyright (c) 2017 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package org.firstinspires.ftc.robotcontroller.external.samples;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;



@TeleOp(name="Basic: Linear OpMode", group="Linear OpMode")

public class BasicOpMode_Linear extends LinearOpMode {

    // Declare OpMode members.
    private ElapsedTime runtime = new ElapsedTime();
    private Servo intakeGate = null;
    private DcMotorEx shooter = null;
    private DcMotorEx intake = null;
    private Servo gate = null;
    private Servo small = null;
    private Servo angle = null;


    private GoBildaPinpointDriver pinpoint;
    private boolean resetButtonWasPressed = false;
    private Servo big =null;

    private DcMotor frontLeftDrive = null;
    private DcMotor backLeftDrive = null;
    private DcMotor frontRightDrive = null;
    private DcMotor backRightDrive = null;

    private double intakeOverRide =0;


static double squareInput(double value) {
    return Math.copySign(value * value, value);
}


    @Override
    public void runOpMode() throws InterruptedException {
        telemetry.addData("Status", "Initialized");
        telemetry.update();

     pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

// Replace these with your measured pod offsets, in millimeters.
// The offsets are pod positions relative to the robot's tracking center.
pinpoint.setOffsets(100.0, 100.0, DistanceUnit.MM);
pinpoint.setEncoderResolution(
//        GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD);



        frontLeftDrive = hardwareMap.get(DcMotor.class, "frontLeftDrive");
        backLeftDrive = hardwareMap.get(DcMotor.class, "backLeftDrive");
        frontRightDrive = hardwareMap.get(DcMotor.class, "frontRightDrive");
        backRightDrive = hardwareMap.get(DcMotor.class, "backRightDrive");


        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        backRightDrive.setDirection(DcMotor.Direction.FORWARD);


pinpoint.resetPosAndIMU(); // Keep the robot still while it resets.

        waitForStart();
        runtime.reset();


        while (opModeIsActive()) {
            double test = 0;






          /*  boolean isLeftTriggerPressed = gamepad2.left_trigger > .5;
            boolean wasLastLeftTriggerPressed = lastLeftTrigger > .5;
            if (isLeftTriggerPressed  && !wasLastLeftTriggerPressed )
                shooterPower = shooterPower + 100;

            boolean isRightTriggerPressed = gamepad2.right_trigger > .5;
            boolean wasLastRightTriggerPressed = lastRightTrigger > .5;
            if (isRightTriggerPressed  && !wasLastRightTriggerPressed )
                shooterPower = shooterPower - 100;

             final float MAXSPEED = 2700;
            if (shooterPower < -MAXSPEED)
                shooterPower = -MAXSPEED;
            if (shooterPower > MAXSPEED)
                shooterPower = MAXSPEED;

            if (gamepad2.left_bumper && !lastLeftBumber)
                shooterPower = 0;

        shooter.setVelocity(shooterPower);

            lastRightTrigger = gamepad2.right_trigger;
            lastLeftTrigger = gamepad2.left_trigger;
            lastLeftBumber = gamepad2.left_bumper;*/

            // SERVO SECTION






boolean resetButtonPressed = gamepad1.a;

if (resetButtonPressed && !resetButtonWasPressed) {
    pinpoint.setPosition(
            new Pose2D(DistanceUnit.MM, 0, 0, AngleUnit.RADIANS, 0));
}

resetButtonWasPressed = resetButtonPressed;


pinpoint.update();

double heading = pinpoint.getHeading(AngleUnit.RADIANS);

double fieldStrafe = squareInput(gamepad1.left_stick_x);
double fieldForward = squareInput(-gamepad1.left_stick_y);// Note: pushing stick forward gives negative value
double turn = squareInput(gamepad1.right_stick_x);

// Convert field-relative input into robot-relative input.
double strafe = fieldStrafe * Math.cos(heading)
              + fieldForward * Math.sin(heading);
double forward = -fieldStrafe * Math.sin(heading)
               + fieldForward * Math.cos(heading);


double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(turn), 1.0);

double frontLeftPower  = (forward + strafe + turn) / denominator;
double frontRightPower = (forward - strafe - turn) / denominator;
double backLeftPower   = (forward - strafe + turn) / denominator;
double backRightPower  = (forward + strafe - turn) / denominator;

            frontLeftDrive.setPower(frontLeftPower);
            frontRightDrive.setPower(frontRightPower);
            backLeftDrive.setPower(backLeftPower);
            backRightDrive.setPower(backRightPower);

            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);


            telemetry.update();




        }
    }
}
