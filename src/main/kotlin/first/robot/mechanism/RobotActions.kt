package first.robot.mechanism

import first.robot.Constants.ElevatorConstants
import first.robot.Constants.IntakeConstants
import first.robot.Constants.ManipConstants
import first.robot.Constants.PantryLevel
import first.robot.RobotContainer
import first.robot.mechanism.elevator.ElevatorSubsystem
import first.robot.mechanism.intake.IntakeSubsystem
import first.robot.mechanism.manip.ManipSubsystem
import org.wpilib.command3.Command
import org.wpilib.units.Units

class RobotActions(
    robotContainer: RobotContainer,
) {
    val intake: IntakeSubsystem = robotContainer.intake
    val manip: ManipSubsystem = robotContainer.manip
    val elevator: ElevatorSubsystem = robotContainer.elevator

    fun deployAndIntake(): Command =
        Command
            .requiring(intake)
            .executing { coroutine ->
                coroutine.await(intake.setPivot(IntakeConstants.PIVOT_DOWN_RADS))
                coroutine.await(
                    intake.setIntakeRollers(
                        IntakeConstants.INTAKE_TOP_IN,
                        IntakeConstants.INTAKE_SIDE_IN,
                    ),
                )
            }.named("deployAndIntake")

    fun retractIntake(): Command =
        Command
            .requiring(intake)
            .executing { coroutine ->
                coroutine.await(intake.setPivot(IntakeConstants.PIVOT_FEED_MANIP_RADS))
                coroutine.await(intake.setIntakeRollers(0.0, 0.0))
            }.named("retractIntake")

    fun ovenPos(): Command =
        Command
            .requiring(intake)
            .executing { coroutine ->
                coroutine.await(
                    intake.setPivot(IntakeConstants.PIVOT_OVEN_ANGLE_RADS),
                )
            }.named("ovenPos")

    fun outtakeCarrot(): Command =
        Command
            .noRequirements { coroutine ->
                if (intake.scoringInOven()) {
                    coroutine.await(
                        intake.setIntakeRollers(
                            IntakeConstants.INTAKE_TOP_OUT,
                            IntakeConstants.INTAKE_SIDE_OUT,
                        ),
                    )
                } else {
                    coroutine.await(
                        manip.setManipRoller(ManipConstants.MANIP_OUTTAKE_VOLTAGE),
                    )
                }
                coroutine.await(elevator.setElevatorPos(ElevatorConstants.STOW_ELEVATOR))
            }.named("outtakeCarrot")

    fun scoreOnPantry(pos: PantryLevel): Command =
        Command
            .requiring(intake, manip, elevator)
            .executing { coroutine ->
                coroutine.await(intake.setPivot(IntakeConstants.PIVOT_FEED_MANIP_RADS))

                coroutine.awaitAll(
                    manip.setWristPosition(ManipConstants.STOW_MANIP),
                    elevator.setElevatorPos(ElevatorConstants.STOW_ELEVATOR),
                )
                coroutine.await(manip.setManipRoller(ManipConstants.MANIP_INTAKE_VOLTAGE))
                coroutine.await(
                    intake.setIntakeRollers(
                        IntakeConstants.INTAKE_TOP_OUT,
                        IntakeConstants.INTAKE_SIDE_OUT,
                    ),
                )

                coroutine.wait(Units.Second.of(2.0))
                coroutine.awaitAll(
                    intake.setIntakeRollers(0.0, 0.0),
                    manip.setWristPosition(pos.manipPos),
                )
                coroutine.wait(Units.Second.of(1.0))
                coroutine.await(manip.setManipRoller(0.0))
                coroutine.await(elevator.setElevatorPos(pos.elevatorPos))
            }.named("Scoring on pantry")

    fun safeManip(): Command =

        Command
            .noRequirements { coroutine ->
                coroutine.await(manip.setWristPosition(ManipConstants.STOW_MANIP))
            }.named("safeManip")

    fun stow(): Command =
        Command
            .requiring(manip, elevator)
            .executing { coroutine ->
                coroutine.await(manip.setWristPosition(ManipConstants.STOW_MANIP))
                coroutine.awaitAll(
                    manip.setManipRoller(0.0),
                    intake.setIntakeRollers(0.0, 0.0),
                )
                coroutine.await(elevator.setElevatorPos(ElevatorConstants.STOW_ELEVATOR))
            }.named("stow")
}
