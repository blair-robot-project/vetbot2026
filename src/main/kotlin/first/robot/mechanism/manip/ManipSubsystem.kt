package first.robot.mechanism.manip

import org.littletonrobotics.junction.Logger
import org.wpilib.command3.Command
import org.wpilib.command3.Mechanism
import kotlin.math.PI
import kotlin.math.abs

class ManipSubsystem(
    private val io: ManipIO,
) : Mechanism {
    private val inputs: ManipIOInputsAutoLogged = ManipIOInputsAutoLogged()
    val wristPivotAngle: Double
        get() = inputs.wristMotorAngle

    var rollerTargetVoltage: Double = 0.0
    var wristTargetRads: Double = 0.0

    fun periodic() {
        io.updateInputs(inputs)
        Logger.processInputs("Manipulator", inputs)
        Logger.recordOutput("Manipulator/WristTarget", wristTargetRads)
        Logger.recordOutput("Manipulator/RollerTargetVoltage", rollerTargetVoltage)
        Logger.recordOutput("Manipulator/inTolerance", wristPositionWithinTolerance())
    }

    fun setManipRoller(volt: Double): Command =
        run { coroutine ->
            rollerTargetVoltage = volt
            io.setRollerVoltage(rollerTargetVoltage)
            coroutine.yield()
        }.named("set manip roller to $volt")

    fun setWristPosition(setpoint: Double): Command =
        run { coroutine ->
            wristTargetRads = setpoint
            io.setWristAngle(wristTargetRads)
            coroutine.yield()
        }.named("set wrist to $wristTargetRads")

    fun wristPositionWithinTolerance(): Boolean = abs(wristTargetRads - wristTargetRads) < PI / 12.0
}
