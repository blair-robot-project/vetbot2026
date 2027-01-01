package first.robot
import first.robot.RobotContainer.drive
import org.littletonrobotics.junction.AutoLogOutput
import org.littletonrobotics.junction.LoggedRobot
import org.littletonrobotics.junction.Logger
import org.littletonrobotics.junction.networktables.NT4Publisher
import org.wpilib.command3.Scheduler
import org.wpilib.driverstation.DriverStation
import org.wpilib.math.geometry.Pose3d
import org.wpilib.math.geometry.Rotation3d
import org.wpilib.system.DataLogManager

class Robot : LoggedRobot() {
    private val robotContainer = RobotContainer

    @AutoLogOutput
    private val scheduler = Scheduler.getDefault()

    init {
        DataLogManager.start()
        DriverStation.startDataLog(DataLogManager.getLog(), true)

        Logger.addDataReceiver(NT4Publisher())
        Logger.start()

        robotContainer.bindings.bindControls()
    }

    override fun startCompetition() {
        super.startCompetition()
    }

    override fun teleopStart() {
        robotContainer.drive.defaultCommand =
            drive.swerveRequestCommand(
                robotContainer.drive,
                { -robotContainer.driveController.leftY },
                { -robotContainer.driveController.leftX },
                { -robotContainer.driveController.rightX },
            )
    }

    override fun robotPeriodic() {
        robotContainer.elevator.periodic()
        robotContainer.intake.periodic()
        robotContainer.manip.periodic()
        robotContainer.drive.periodic()
        logComponents()
        scheduler.run()
    }

    override fun enabledPeriodic() {}

    override fun driverStationConnected() {}

    override fun autonomousStart() {}

    override fun autonomousPeriodic() {}

    override fun autonomousEnd() {}

    override fun teleopPeriodic() {}

    override fun teleopEnd() {}

    override fun disabledStart() {}

    override fun disabledPeriodic() {}

    override fun disabledEnd() {}

    fun logComponents() {
        val intakePivotAngle = robotContainer.intake.pivotAngleRads
        val elevatorPos = robotContainer.elevator.elevatorPos
        val manipPivotAngle = -(robotContainer.manip.wristPivotAngle / (Math.PI * 2))
        Logger.recordOutput(
            "FinalComponentsPoses",
            // Manip to Elevator Piece
            Pose3d(
                -0.125 - 0.015,
                0.0,
                0.735 + 0.235 + elevatorPos,
                Rotation3d.ZERO,
            ),
            // Manip Pivot Point
            Pose3d(
                0.140 - 0.010,
                0.0,
                0.800 + 0.275 + elevatorPos,
                Rotation3d(
                    0.0,
                    manipPivotAngle + 1.194,
                    0.0,
                ),
            ),
            // Stage 2 of Elevator
            Pose3d(
                -0.123,
                0.0,
                -0.140 + 0.235 + elevatorPos,
                Rotation3d.ZERO,
            ),
            // Stage 1 of Elevator
            Pose3d(
                -0.123,
                0.0,
                0.065,
                Rotation3d.ZERO,
            ),
            // Drivetrain to Intake
            Pose3d(
                0.054,
                0.0,
                0.044,
                Rotation3d.ZERO,
            ),
            // Intake Pivot
            Pose3d(
                0.287808,
                0.0,
                0.291,
                Rotation3d(
                    0.0,
                    -intakePivotAngle + 0.652,
                    0.0,
                ),
            ),
        )
    }
}
