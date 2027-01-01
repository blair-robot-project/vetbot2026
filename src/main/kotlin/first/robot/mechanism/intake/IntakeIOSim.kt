package first.robot.mechanism.intake

import com.revrobotics.sim.SparkMaxSim
import first.robot.Constants
import first.robot.Constants.IntakeConstants
import first.robot.mechanism.intake.IntakeIOHardware
import org.littletonrobotics.junction.Logger
import org.wpilib.math.system.DCMotor
import org.wpilib.math.system.LinearSystem
import org.wpilib.math.system.Models
import org.wpilib.math.util.UnitConversions
import org.wpilib.simulation.FlywheelSim
import org.wpilib.simulation.SingleJointedArmSim
import org.wpilib.units.Units
import org.wpilib.units.Units.RadiansPerSecond

class IntakeIOSim : IntakeIOHardware() {
    var pivotSim =
        SingleJointedArmSim(
            DCMotor.getKrakenX44(2),
            IntakeConstants.PIVOT_GEARING,
            IntakeConstants.PIVOT_MOI_KG_MM,
            IntakeConstants.PIVOT_ARM_LENGTH,
            IntakeConstants.PIVOT_MIN_RADS,
            IntakeConstants.PIVOT_MAX_RADS,
            true,
            IntakeConstants.PIVOT_MIN_RADS,
        )

    var topRollerFlywheelSim =
        FlywheelSim(
            Models.angularVelocityFromPhysicalConstants(
                DCMotor.getKrakenX60(1),
                IntakeConstants.ROLLER_MOI_KG_MM,
                IntakeConstants.TOP_ROLLER_GEARING,
            ),
            DCMotor.getKrakenX60(1),
        )

    var bottomRollerFlywheelSim =
        FlywheelSim(
            Models.angularVelocityFromPhysicalConstants(
                DCMotor.getNeo(1),
                IntakeConstants.ROLLER_MOI_KG_MM,
                IntakeConstants.BOTTOM_ROLLER_GEARING,
            ),
            DCMotor.getNeo(1),
        )

    private val rightPivotSim = rightPivot.simState
    private val leftPivotSim = leftPivot.simState
    private val topRollerSim = topRoller.simState
    private val bottomRollerSim = SparkMaxSim(bottomRoller, DCMotor.getNeo(1))

    override fun updateInputs(inputs: IntakeIO.IntakeInputs) {
        rightPivotSim.setSupplyVoltage(12.0)
        leftPivotSim.setSupplyVoltage(12.0)
        pivotSim.setInput(rightPivotSim.motorVoltage)

        rightPivotSim.setRotorVelocity(
            UnitConversions.radiansToRotations(pivotSim.velocity) *
                IntakeConstants.PIVOT_SENSOR_MECH_RATIO,
        )
        rightPivotSim.setRawRotorPosition(
            UnitConversions.radiansToRotations(pivotSim.angle) *
                IntakeConstants.PIVOT_SENSOR_MECH_RATIO,
        )
        leftPivotSim.setRotorVelocity(
            UnitConversions.radiansToRotations(pivotSim.velocity) *
                IntakeConstants.PIVOT_SENSOR_MECH_RATIO,
        )
        leftPivotSim.setRawRotorPosition(
            UnitConversions.radiansToRotations(pivotSim.angle) *
                IntakeConstants.PIVOT_SENSOR_MECH_RATIO,
        )
        pivotSim.update(Constants.LOOP_TIME)

        topRollerSim.setSupplyVoltage(12.0)
        topRollerFlywheelSim.setInput(topRollerSim.motorVoltage)
        topRollerSim.setRotorVelocity(
            UnitConversions.radiansToRotations(topRollerFlywheelSim.angularVelocity) *
                IntakeConstants.TOP_ROLLER_SENSOR_MECH_RATIO,
        )
        topRollerFlywheelSim.update(Constants.LOOP_TIME)

        bottomRollerFlywheelSim.setInputVoltage(
            bottomRollerSim
                .iterate(
                    RadiansPerSecond.of(
                        bottomRollerFlywheelSim.angularVelocity *
                            IntakeConstants.BOTTOM_ROLLER_SENSOR_MECH_RATIO,
                    ),
                ).magnitude,
        )
        bottomRollerFlywheelSim.update(Constants.LOOP_TIME)

        super.updateInputs(inputs)
    }
}
