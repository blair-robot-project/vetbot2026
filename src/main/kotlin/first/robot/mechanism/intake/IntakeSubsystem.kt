package first.robot.mechanism.intake

import first.robot.Constants
import org.littletonrobotics.junction.Logger
import org.wpilib.command3.Command
import org.wpilib.command3.Mechanism
import java.util.function.BooleanSupplier
import kotlin.math.abs

class IntakeSubsystem(
    private val io: IntakeIO,
) : Mechanism {
    private val inputs: IntakeInputsAutoLogged = IntakeInputsAutoLogged()

    var pivotTargetRads: Double = 0.0 // Angle = Radians.of(0.0)

    val pivotAngleRads: Double
        get() = inputs.rightPivotPositionRads

    var topRollerTargetVolts: Double = 0.0
    val topRollerVolts: Double
        get() = inputs.topRollerAppliedVolts

    var bottomRollerTargetVolts: Double = 0.0
    val bottomRollerVolts: Double
        get() = inputs.bottomRollerAppliedVolts

    fun periodic() {
        io.updateInputs(inputs)
        Logger.processInputs("Intake", inputs)
        Logger.recordOutput("Intake/Pivot target pos rads", pivotTargetRads)
        Logger.recordOutput("Intake/Top Roller target volts", topRollerTargetVolts)
        Logger.recordOutput("Intake/Bottom Roller target volts", bottomRollerTargetVolts)
    }

    fun setPivot(pos: Double): Command =
        run { coroutine ->
            pivotTargetRads = pos
            io.setPivotAngle(pivotTargetRads)
            coroutine.waitUntil { abs(pivotAngleRads - pos) < 0.05 }
        }.named("Set Pivot to $pivotTargetRads")

    fun setIntakeRollers(
        topVolts: Double,
        bottomVolts: Double,
    ): Command =
        run({ coroutine ->
            topRollerTargetVolts = topVolts
            bottomRollerTargetVolts = bottomVolts
            io.setRollerVoltage(topRollerTargetVolts, bottomRollerTargetVolts)
            coroutine.yield()
        }).named("Set Intake Rollers to $topRollerTargetVolts and $bottomRollerTargetVolts")

    fun scoringInOven() = abs(pivotAngleRads - Constants.IntakeConstants.PIVOT_OVEN_ANGLE_RADS) < 0.3
}
