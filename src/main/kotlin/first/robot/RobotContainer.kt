package first.robot

import first.robot.Constants.Mode
import first.robot.mechanism.RobotActions
import first.robot.mechanism.drive.DriveIO
import first.robot.mechanism.drive.DriveIOHardware
import first.robot.mechanism.drive.DriveIOSim
import first.robot.mechanism.drive.DriveSubsystem
import first.robot.mechanism.elevator.ElevatorIO
import first.robot.mechanism.elevator.ElevatorIOBlank
import first.robot.mechanism.elevator.ElevatorIOHardware
import first.robot.mechanism.elevator.ElevatorIOSim
import first.robot.mechanism.elevator.ElevatorSubsystem
import first.robot.mechanism.intake.IntakeIO
import first.robot.mechanism.intake.IntakeIOHardware
import first.robot.mechanism.intake.IntakeIOSim
import first.robot.mechanism.intake.IntakeSubsystem
import first.robot.mechanism.manip.ManipIO
import first.robot.mechanism.manip.ManipIOHardware
import first.robot.mechanism.manip.ManipIOSim
import first.robot.mechanism.manip.ManipSubsystem
import org.wpilib.command3.button.CommandXboxController
import org.wpilib.math.geometry.Pose3d

/**
 * This class is where the bulk of the robot should be declared. Since Command-based is a
 * "declarative" paradigm, very little robot logic should actually be handled in the [Robot]
 * periodic methods (other than the scheduler calls). Instead, the structure of the robot (including
 * subsystems, commands, and button mappings) should be declared here.
 */
object RobotContainer {
    val driveController = CommandXboxController(0)

    val drive: DriveSubsystem =
        DriveSubsystem(
            when (Constants.CURRENT_MODE) {
                Mode.REAL -> {
                    DriveIOHardware(
                        TunerConstants.DrivetrainConstants,
                        arrayOf(
                            TunerConstants.FrontLeft,
                            TunerConstants.FrontRight,
                            TunerConstants.BackLeft,
                            TunerConstants.BackRight,
                        ),
                    )
                }

                Mode.SIM -> {
                    DriveIOSim(
                        TunerConstants.DrivetrainConstants,
                        arrayOf(
                            TunerConstants.FrontLeft,
                            TunerConstants.FrontRight,
                            TunerConstants.BackLeft,
                            TunerConstants.BackRight,
                        ),
                    )
                }

                Mode.REPLAY -> {
                    object : DriveIO {}
                }
            },
        )

    val intake: IntakeSubsystem =
        IntakeSubsystem(
            when (Constants.CURRENT_MODE) {
                Mode.REAL -> {
                    IntakeIOHardware()
                }

                Mode.SIM -> {
                    IntakeIOSim()
                }

                Mode.REPLAY -> {
                    object : IntakeIO {}
                }
            },
        )

    val manip: ManipSubsystem =
        ManipSubsystem(
            when (Constants.CURRENT_MODE) {
                Mode.REAL -> {
                    ManipIOHardware()
                }

                Mode.SIM -> {
                    ManipIOSim()
                }

                Mode.REPLAY -> {
                    object : ManipIO {}
                }
            },
        )

    val elevator: ElevatorSubsystem =
        ElevatorSubsystem(
            when (Constants.CURRENT_MODE) {
                Mode.REAL -> {
                    ElevatorIOHardware()
                }

                Mode.SIM -> {
                    ElevatorIOSim()
                }

                Mode.REPLAY -> {
                    ElevatorIOBlank()
                }
            },
        )
    val actions = RobotActions(this)

    val bindings: Bindings = Bindings(this, actions)
}
