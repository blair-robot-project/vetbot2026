package first.robot

import first.robot.Constants.PantryLevel
import first.robot.mechanism.RobotActions
import org.wpilib.command3.Trigger
import org.wpilib.math.geometry.Rotation2d
import org.wpilib.units.Units.Seconds
import kotlin.math.abs

class Bindings(
    val robotContainer: RobotContainer,
    val actions: RobotActions,
) {
    val driver = robotContainer.driveController

    val joysticksMovedPastDeadband: Trigger =
        Trigger {
            abs(driver.leftY) > Constants.DriveConstants.INTERRUPT_DEADBAND ||
                abs(driver.leftX) > Constants.DriveConstants.INTERRUPT_DEADBAND ||
                abs(driver.rightX) > Constants.DriveConstants.INTERRUPT_DEADBAND
        }.debounce(Seconds.of(0.1))

    fun setDefaultCommands() {
    }

    fun bindControls() {
        driver
            .dpadRight()
            .onTrue(
                robotContainer.drive
                    .xLock()
                    .until(joysticksMovedPastDeadband)
                    .named("X Lock"),
            )

        // Reset Gyro
        driver
            .dpadUp()
            .onTrue(
                robotContainer.drive.seedFieldCentric(Rotation2d.ZERO),
            )

        driver
            .leftTrigger()
            .whileTrue(actions.deployAndIntake())
            .onFalse(actions.retractIntake())

        driver
            .b()
            .onTrue(actions.stow())

        driver
            .a()
            .onTrue(actions.outtakeCarrot())

        driver.dpadDown().onTrue(
            actions.safeManip(),
        )

//        driver
//            .a()
//            .onTrue(actions.scoreOnPantry(PantryLevel.L1))

//        driver
//            .b()
//            .onTrue(actions.scoreOnPantry(PantryLevel.L2))

        driver
            .y()
            .onTrue(actions.scoreOnPantry(PantryLevel.L3))

        driver.x().onTrue(actions.ovenPos())
    }
}
