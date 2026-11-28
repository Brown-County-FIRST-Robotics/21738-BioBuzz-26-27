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

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDCoefficients;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.TouchSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

@TeleOp(name="Basic: Linear OpMode", group="Linear OpMode")

public class BasicOpMode_Linear extends LinearOpMode {

    // Declare OpMode members.
    private ElapsedTime runtime = new ElapsedTime();
    private Servo shootAngle = null;
    private DcMotorEx shooter = null;
    private DcMotorEx intake = null;
    private Servo untitledDocument = null;
    private Servo untitledSlideshow = null;
    private TouchSensor sence = null;

    private DcMotor frontLeftDrive = null;
    private DcMotor backLeftDrive = null;
    private DcMotor frontRightDrive = null;
    private DcMotor backRightDrive = null;

//    private Servo
    @Override
    public void runOpMode() {
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        shootAngle = hardwareMap.get(Servo.class, "toyota");
        untitledDocument = hardwareMap.get(Servo.class, "untitledDocument");
        untitledSlideshow = hardwareMap.get(Servo.class, "untitledSlideshow");
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        sence = hardwareMap.get(TouchSensor.class, "test");

        frontLeftDrive = hardwareMap.get(DcMotor.class, "front_left_drive");
        backLeftDrive = hardwareMap.get(DcMotor.class, "back_left_drive");
        frontRightDrive = hardwareMap.get(DcMotor.class, "front_right_drive");
        backRightDrive = hardwareMap.get(DcMotor.class, "back_right_drive");
        //"untitledDocument" - Servo
        //"intake" - First Motor
        //"semo" - Second Motor
        //"toyota" - Servo

        shooter.setDirection(DcMotor.Direction.FORWARD);
        intake.setDirection(DcMotor.Direction.FORWARD);
        // P - Adjusts output based on current speed to reach set speed.
        // I - Adds previous errors to reach set speed.
        // D - Looks at how fast the error is changing.
        // F - Fights resistance/friction against motor.
        PIDFCoefficients pidNew = new PIDFCoefficients(64, 1, 0, 16);
        shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidNew);
        // Please Wait for the game to start (driver presses START)
        waitForStart();
        runtime.reset();

        double shooterPower = 1000;
        boolean lastLeftBumber = true;
        float lastLeftTrigger = 0;
        float lastRightTrigger = 0;
        double intakepower;
        double swallow = gamepad1.right_trigger;
        double out = gamepad1.left_trigger;
        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            double test = 0;

            boolean isLeftTriggerPressed = gamepad1.left_trigger > .5;
            boolean wasLastLeftTriggerPressed = lastLeftTrigger > .5;
            if (isLeftTriggerPressed  && !wasLastLeftTriggerPressed )
                shooterPower = shooterPower + 100;

            boolean isRightTriggerPressed = gamepad1.right_trigger > .5;
            boolean wasLastRightTriggerPressed = lastRightTrigger > .5;
            if (isRightTriggerPressed  && !wasLastRightTriggerPressed )
                shooterPower = shooterPower - 100;

            final float MAXSPEED = 2700;
            if (shooterPower < -MAXSPEED)
                shooterPower = -MAXSPEED;
            if (shooterPower > MAXSPEED)
                shooterPower = MAXSPEED;

            if (gamepad1.left_bumper && !lastLeftBumber)
                shooterPower = 0;

        shooter.setVelocity(shooterPower);

            lastRightTrigger = gamepad1.right_trigger;
            lastLeftTrigger = gamepad1.left_trigger;
            lastLeftBumber = gamepad1.left_bumper;

            // SERVO SECTION
            if (gamepad1.b)
                untitledDocument.setPosition(180);

                // if (gamepad1)

            if (gamepad1.x)
                shootAngle.setPosition(0);

            // TOUCH SENSOR CODE

            if (sence.isPressed())
                shootAngle.setPosition(180);

            if (sence.isPressed())
                test = 1;

            // SHOOTER CODE

            shooter = hardwareMap.get(DcMotorEx.class, "shooter");
            shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidNew);

            // DRIVE CODE

            frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
            frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
            backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
            backRightDrive.setDirection(DcMotor.Direction.FORWARD);


            double max;

            double axial   = -gamepad1.left_stick_y;  // Note: pushing stick forward gives negative value
            double lateral =  gamepad1.left_stick_x;
            double yaw     =  gamepad1.right_stick_x;

            double frontLeftPower  = axial + lateral + yaw;
            double frontRightPower = axial - lateral - yaw;
            double backLeftPower   = axial - lateral + yaw;
            double backRightPower  = axial + lateral - yaw;

            max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
            max = Math.max(max, Math.abs(backLeftPower));
            max = Math.max(max, Math.abs(backRightPower));

            if (max > 1.0) {
                frontLeftPower  /= max;
                frontRightPower /= max;
                backLeftPower   /= max;
                backRightPower  /= max;
            }
            frontLeftDrive.setPower(frontLeftPower);
            frontRightDrive.setPower(frontRightPower);
            backLeftDrive.setPower(backLeftPower);
            backRightDrive.setPower(backRightPower);

            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);

            // leftPower  = -gamepad1.left_stick_y ;
            // rightPower = -gamepad1.right_stick_y ;

            // Send calculated power to wheels

            intakepower = -1 * SignedSquare(swallow)+1 * SignedSquare(out);

            telemetry.addData("test", test);

            telemetry.addData("shoot", shooter.getVelocity());
            telemetry.addData("Shooter Power", shooterPower);
            telemetry.update();




        }
    }public double SignedSquare(double x) {
        return Math.copySign(x * x, x); // Preserves the sign of x
    }}
