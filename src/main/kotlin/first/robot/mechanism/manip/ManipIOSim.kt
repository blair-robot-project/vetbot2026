package first.robot.mechanism.manip

import com.ctre.phoenix6.sim.TalonFXSimState
import first.robot.Constants
import first.robot.Constants.ManipConstants
import org.wpilib.math.system.DCMotor
import org.wpilib.math.system.Models
import org.wpilib.math.util.UnitConversions
import org.wpilib.simulation.FlywheelSim
import org.wpilib.simulation.SingleJointedArmSim
import org.wpilib.system.RobotController

class ManipIOSim : ManipIOHardware() {
    private val rollerSim: FlywheelSim =
        FlywheelSim(
            Models.angularVelocityFromPhysicalConstants(
                DCMotor.getKrakenX44(1),
                ManipConstants.ROLL_MOI_KG_MM,
                ManipConstants.ROLL_GEARING,
            ),
            DCMotor.getKrakenX44(1),
        )

    private val wristSim: SingleJointedArmSim =
        SingleJointedArmSim(
            DCMotor.getKrakenX44(1),
            ManipConstants.WRIST_GEARING,
            ManipConstants.WRIST_MOI_KG_MM,
            ManipConstants.ARM_LENGTH_METERS,
            ManipConstants.MIN_ANGLE_RADS,
            ManipConstants.MAX_ANGLE_RADS,
            true,
            ManipConstants.MIN_ANGLE_RADS,
        )

    private val rollerMotorSim = rollerMotor.simState
    private val wristMotorSim = wristMotor.simState

    init {
        rollerMotorSim.setMotorType(TalonFXSimState.MotorType.KrakenX44)
        wristMotorSim.setMotorType(TalonFXSimState.MotorType.KrakenX44)
        wristMotorSim.setRawRotorPosition(
            UnitConversions.radiansToRotations(ManipConstants.MIN_ANGLE_RADS) * ManipConstants.WRIST_GEARING,
        )
    }

    override fun updateInputs(inputs: ManipIO.ManipIOInputs) {
        rollerMotorSim.setSupplyVoltage(RobotController.getBatteryVoltage())
        rollerSim.setInput(rollerMotorSim.motorVoltage)
        rollerSim.update(Constants.LOOP_TIME)

        val rollRotorRps = UnitConversions.radiansToRotations(rollerSim.angularVelocity) * ManipConstants.ROLL_GEARING
        rollerMotorSim.setRotorVelocity(rollRotorRps)

        wristMotorSim.setSupplyVoltage(RobotController.getBatteryVoltage())
        wristSim.setInput(-wristMotorSim.motorVoltage)
        wristSim.update(Constants.LOOP_TIME)
        wristMotorSim.setRawRotorPosition(
            -UnitConversions.radiansToRotations(wristSim.angle) * ManipConstants.WRIST_GEARING,
        )
        wristMotorSim.setRotorVelocity(
            UnitConversions.radiansToRotations(wristSim.velocity) * ManipConstants.WRIST_GEARING,
        )

        super.updateInputs(inputs)
    }
}
