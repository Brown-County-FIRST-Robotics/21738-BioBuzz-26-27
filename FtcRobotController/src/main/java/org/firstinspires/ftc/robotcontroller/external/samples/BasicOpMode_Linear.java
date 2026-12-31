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

    private final double start_heading = -90.0/180*3.14159;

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
        pinpoint.setPosition(new Pose2D(DistanceUnit.MM, 0, 0, AngleUnit.RADIANS, start_heading));

        intakeGate = hardwareMap.get(Servo.class, "intakeGate"); // DRIVER (GP1) x y
        gate = hardwareMap.get(Servo.class, "gate");  // GP2 Left Bumper
        small = hardwareMap.get(Servo.class, "small"); // GP2 x y
        big = hardwareMap.get(Servo.class,"big"); // GP2 a b
        shooter = hardwareMap.get(DcMotorEx.class, "shooter"); // GP2 Left Bumper
        intake = hardwareMap.get(DcMotorEx.class, "intake"); // DRIVER (GP1) Right Bumper
        angle = hardwareMap.get(Servo.class,"angle"); // DRIVER (GP1) DPad Up Down


        frontLeftDrive = hardwareMap.get(DcMotor.class, "frontLeftDrive");
        backLeftDrive = hardwareMap.get(DcMotor.class, "backLeftDrive");
        frontRightDrive = hardwareMap.get(DcMotor.class, "frontRightDrive");
        backRightDrive = hardwareMap.get(DcMotor.class, "backRightDrive");


        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        backRightDrive.setDirection(DcMotor.Direction.FORWARD);


        shooter.setDirection(DcMotor.Direction.FORWARD);
        intake.setDirection(DcMotor.Direction.FORWARD);
        // P - Adjusts output based on current speed to reach set speed.
        // I - Adds previous errors to reach set speed.
        // D - Looks at how fast the error is changing.
        // F - Fights resistance/friction against motor.
        PIDFCoefficients pidNew = new PIDFCoefficients(64, 1, 0, 16);
        shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidNew);
        // Please Wait for the game to start (driver presses START)

        pinpoint.resetPosAndIMU(); // Keep the robot still while it resets.


        waitForStart();
        pinpoint.setPosition(new Pose2D(DistanceUnit.MM, 0, 0, AngleUnit.RADIANS, start_heading));
        runtime.reset();

        double shooterPower = 1600;
        boolean lastLeftBumber = true;
        float lastLeftTrigger = 0;
        float lastRightTrigger = 0;
        double intakepower = 0;
        double swallow = gamepad2.right_trigger;
        double out = gamepad2.left_trigger;
        // run until the end of the match (driver presses STOP)


        int step = 0;
        int stepBig = 0;
        ElapsedTime timer = new ElapsedTime();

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


            if (gamepad2.left_bumper)
                gate.setPosition(0);
            if (gamepad2.right_bumper)
                gate.setPosition(90.0/300);

            if (gamepad2.x) {
                small.setPosition(0);

            }
            if (gamepad2.y) {
                small.setPosition(25.0 / 300);

                intakeOverRide=1;
                intake.setVelocity(0);


            }

            if (gamepad2.a)
                big.setPosition(0);
            if (gamepad2.b)
                big.setPosition(35.0/300);



            double kickerValue = 10;

            if (gamepad1.left_trigger_pressed)
                kickerValue =kickerValue +1 ;

            if (kickerValue % 2==0) {
                intakeGate.setPosition(180.0 / 300);
                telemetry.speak("WORKS!");
                telemetry.update();
            }
            if (kickerValue % 2==1)
                intakeGate.setPosition(0);

            if (gamepad2.dpad_down){
                angle.setPosition(15.0/300);
                shooterPower = 2200;}

            if (gamepad2.dpad_up){
                angle.setPosition(20.0/300);
                shooterPower = 1600;}

            if (gamepad2.dpad_left){
                angle.setPosition(20.0/300);
                shooterPower = 2200;}

            if (gamepad2.dpad_right){
                angle.setPosition(20.0/300);
                shooterPower = 2200;}  //this is the one for big ball
            //good, do not change

            // TOUCH SENSOR CODE








/// ////////// SMALL BALL SHOOOOOOTEEER
            if (step == 0 && gamepad2.right_trigger_pressed) {
                shooter.setVelocity(shooterPower);
                step = 1;
            }
            if (step == 1 && Math.abs(shooter.getVelocity() - shooterPower) < 100) {
                small.setPosition(25.0 / 300);
                timer.reset();
                step = 2;
            }

            if (step == 2 && timer.seconds() >= .250) {

                small.setPosition(0);
                timer.reset();
                step = 3;}

            if (step == 3 && timer.seconds() >= 2.0) {
                intakeOverRide =0;
                shooter.setVelocity(0);
                step = 0;
            }
/// //////// gigle
//        if (gamepad1.a)
 //           (move this way and that way then stop)








            /// BIG BALL SHOOTER
            if (stepBig == 0 && gamepad2.left_trigger_pressed) {
                shooter.setVelocity(2200);
                stepBig = 1;
            }
            if (stepBig == 1 && Math.abs(shooter.getVelocity() - 2200) < 100) {
                gate.setPosition(100.0/300);
                timer.reset();
                stepBig = 2;
            }

            if (stepBig == 2 && timer.seconds() >= .750) {

                gate.setPosition(0);
                timer.reset();
                stepBig = 3;}

            if (stepBig == 3 && timer.seconds() >= 2.0) {
                intakeOverRide =0;
                shooter.setVelocity(0);
                stepBig = 0;
            }



            boolean resetButtonPressed = gamepad1.a;

            if (resetButtonPressed && !resetButtonWasPressed) {
                pinpoint.setPosition(new Pose2D(DistanceUnit.MM, 0, 0, AngleUnit.RADIANS, start_heading));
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
            telemetry.addData("Heading", heading);
            telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);



            if (gamepad1.right_trigger_pressed || intakeOverRide>0)
                intake.setVelocity(-2000);
            else intake.setVelocity(0);






            telemetry.addData("test", "2");
            telemetry.addData("K#", kickerValue);
            telemetry.addData("shoot", shooter.getVelocity());
            telemetry.addData("Shooter Power", shooterPower);
            telemetry.addData("intake",intake.getVelocity());
//            telemetry.addData("step", "%d %2.1f", step, timer.seconds());
            telemetry.addData("step", step);
            telemetry.addData("stepBig", step);
            telemetry.addData("timer", timer.seconds());
            telemetry.update();




        }
    }
}