package first.robot.mechanism.intake

import com.ctre.phoenix6.BaseStatusSignal
import com.ctre.phoenix6.CANBus
import com.ctre.phoenix6.configs.Slot0Configs
import com.ctre.phoenix6.configs.TalonFXConfiguration
import com.ctre.phoenix6.controls.PositionVoltage
import com.ctre.phoenix6.controls.VoltageOut
import com.ctre.phoenix6.hardware.ParentDevice
import com.ctre.phoenix6.hardware.TalonFX
import com.ctre.phoenix6.signals.GravityTypeValue
import com.revrobotics.PersistMode
import com.revrobotics.ResetMode
import com.revrobotics.spark.SparkMax
import com.revrobotics.spark.config.SparkBaseConfig
import com.revrobotics.spark.config.SparkMaxConfig
import first.robot.Constants.IntakeConstants
import first.robot.Constants.ManipConstants
import frc.team449.util.PhoenixUtil.tryUntilOk
import org.wpilib.hardware.bus.CANPort
import org.wpilib.units.Units
import kotlin.math.PI

open class IntakeIOHardware : IntakeIO {
    val rightPivot = TalonFX(IntakeConstants.RIGHT_PIVOT_ID, CANBus())
    val leftPivot = TalonFX(IntakeConstants.LEFT_PIVOT_ID, CANBus())
    val topRoller = TalonFX(IntakeConstants.TOP_ROLLER_ID, CANBus())
    val bottomRoller =
        SparkMax(
            CANPort.CAN_D0,
            IntakeConstants.BOTTOM_ROLLER_ID,
            IntakeConstants.BOTTOM_ROLLER_TYPE,
        )

    private val pivotPositionRequest = PositionVoltage(0.0)
    private val rollerVoltageRequest = VoltageOut(0.0)

    private val rightPivotVoltage = rightPivot.motorVoltage
    private val rightPivotPosition = rightPivot.position
    private val rightPivotVelocity = rightPivot.velocity
    private val rightPivotSupply = rightPivot.supplyCurrent
    private val rightPivotStator = rightPivot.statorCurrent
    private val rightPivotTemp = rightPivot.deviceTemp

    private val leftPivotVoltage = leftPivot.motorVoltage
    private val leftPivotPosition = leftPivot.position
    private val leftPivotVelocity = leftPivot.velocity
    private val leftPivotSupply = leftPivot.supplyCurrent
    private val leftPivotStator = leftPivot.statorCurrent
    private val leftPivotTemp = leftPivot.deviceTemp

    private val topRollerVoltage = topRoller.motorVoltage
    private val topRollerVelocity = topRoller.velocity
    private val topRollerSupply = topRoller.supplyCurrent
    private val topRollerStator = topRoller.statorCurrent
    private val topRollerTemp = topRoller.deviceTemp

    private val bottomRollerVoltage: Double
        get() = bottomRoller.appliedOutput.get() * bottomRoller.busVoltage.get()

    private val intakeSignals =
        arrayOf(
            rightPivotVoltage,
            rightPivotPosition,
            rightPivotVelocity,
            rightPivotSupply,
            rightPivotStator,
            rightPivotTemp,
            leftPivotVoltage,
            leftPivotPosition,
            leftPivotVelocity,
            leftPivotSupply,
            leftPivotStator,
            leftPivotTemp,
            topRollerVoltage,
            topRollerVelocity,
            topRollerSupply,
            topRollerStator,
            topRollerTemp,
        )

    private val rightPivotIsConnected: Boolean
        get() =
            BaseStatusSignal.isAllGood(
                rightPivotVoltage,
                rightPivotPosition,
                rightPivotVelocity,
                rightPivotSupply,
                rightPivotStator,
            )

    private val leftPivotIsConnected: Boolean
        get() =
            BaseStatusSignal.isAllGood(
                leftPivotVoltage,
                leftPivotPosition,
                leftPivotVelocity,
                leftPivotSupply,
                leftPivotStator,
            )

    private val topRollerIsConnected: Boolean
        get() =
            BaseStatusSignal.isAllGood(
                topRollerVoltage,
                topRollerVelocity,
                topRollerSupply,
                topRollerStator,
            )

    init {
        tryUntilOk(5) { rightPivot.configurator.apply(rightPivotConfig) }
        tryUntilOk(5) { leftPivot.configurator.apply(leftPivotConfig) }
        tryUntilOk(5) { topRoller.configurator.apply(topRollerConfig) }
        bottomRoller.configure(
            bottomRollerConfig,
            ResetMode.kResetSafeParameters,
            PersistMode.kPersistParameters,
        )
        BaseStatusSignal.setUpdateFrequencyForAll(50.0, *intakeSignals)
        ParentDevice.optimizeBusUtilizationForAll(rightPivot, leftPivot, topRoller)
    }

    override fun updateInputs(inputs: IntakeIO.IntakeInputs) {
        BaseStatusSignal.refreshAll(*intakeSignals)

        inputs.leftPivotConnected = leftPivotIsConnected
        inputs.leftPivotAppliedVolts = leftPivotVoltage.value.`in`(Units.Volts)
        inputs.leftPivotPositionRads = leftPivotPosition.value.`in`(Units.Radians)
        inputs.leftPivotVelocityRadsPerSec = leftPivotVelocity.value.`in`(Units.RadiansPerSecond)
        inputs.leftPivotSupplyCurrentAmps = leftPivotSupply.value.`in`(Units.Amps)
        inputs.leftPivotStatorCurrentAmps = leftPivotStator.value.`in`(Units.Amps)
        inputs.leftPivotTempCelsius = leftPivotTemp.value.`in`(Units.Celsius)

        inputs.rightPivotConnected = rightPivotIsConnected
        inputs.rightPivotAppliedVolts = rightPivotVoltage.value.`in`(Units.Volts)
        inputs.rightPivotPositionRads = rightPivotPosition.value.`in`(Units.Radians)
        inputs.rightPivotVelocityRadsPerSec = rightPivotVelocity.value.`in`(Units.RadiansPerSecond)
        inputs.rightPivotSupplyCurrentAmps = rightPivotSupply.value.`in`(Units.Amps)
        inputs.rightPivotStatorCurrentAmps = rightPivotStator.value.`in`(Units.Amps)
        inputs.rightPivotTempCelsius = rightPivotTemp.value.`in`(Units.Celsius)

        inputs.topRollerConnected = topRollerIsConnected
        inputs.topRollerAppliedVolts = topRollerVoltage.value.`in`(Units.Volts)
        inputs.topRollerVelocityRadsPerSec = topRollerVelocity.value.`in`(Units.RadiansPerSecond)
        inputs.topRollerSupplyCurrentAmps = topRollerSupply.value.`in`(Units.Amps)
        inputs.topRollerStatorCurrentAmps = topRollerStator.value.`in`(Units.Amps)
        inputs.topRollerTempCelsius = topRollerTemp.value.`in`(Units.Celsius)

        inputs.bottomRollerVelocityRadsPerSec = bottomRoller.encoder.velocity.get()
        inputs.bottomRollerSupplyCurrentAmps = bottomRoller.outputCurrent.get()
        inputs.bottomRollerTempCelsius = bottomRoller.motorTemperature.get()
        inputs.bottomRollerAppliedVolts = bottomRollerVoltage
    }

    override fun setPivotAngle(angle: Double) {
        val request = pivotPositionRequest.withPosition(angle / (2.0 * PI))
        rightPivot.setControl(request)
        leftPivot.setControl(request)
    }

    override fun setRollerVoltage(
        topVolts: Double,
        sideVolts: Double,
    ) {
        topRoller.setControl(rollerVoltageRequest.withOutput(topVolts))
        bottomRoller.setVoltage(sideVolts)
    }

    companion object {
        val rightPivotConfig =
            TalonFXConfiguration().apply {
                CurrentLimits.apply {
                    SupplyCurrentLimit = IntakeConstants.PIVOT_SUPPLY_LIMIT
                    StatorCurrentLimit = IntakeConstants.PIVOT_STATOR_LIMIT
                }

                MotorOutput.apply {
                    NeutralMode = IntakeConstants.RIGHT_PIVOT_NEUTRAL_MODE
                    Inverted = IntakeConstants.RIGHT_PIVOT_INVERSION
                }

                Feedback.SensorToMechanismRatio = IntakeConstants.PIVOT_SENSOR_MECH_RATIO

                Slot0 =
                    Slot0Configs().apply {
                        kP = IntakeConstants.KP
                        kI = IntakeConstants.KI
                        kD = IntakeConstants.KD
                        kV = IntakeConstants.KV
                        kG = IntakeConstants.KG
                        GravityType = GravityTypeValue.Arm_Cosine
                    }
            }

        val leftPivotConfig =
            TalonFXConfiguration().apply {
                CurrentLimits.apply {
                    SupplyCurrentLimit = IntakeConstants.PIVOT_SUPPLY_LIMIT
                    StatorCurrentLimit = IntakeConstants.PIVOT_STATOR_LIMIT
                }

                MotorOutput.apply {
                    NeutralMode = IntakeConstants.LEFT_PIVOT_NEUTRAL_MODE
                    Inverted = IntakeConstants.LEFT_PIVOT_INVERSION
                }

                Feedback.SensorToMechanismRatio = IntakeConstants.PIVOT_SENSOR_MECH_RATIO

                Slot0 =
                    Slot0Configs().apply {
                        kP = IntakeConstants.KP
                        kI = IntakeConstants.KI
                        kD = IntakeConstants.KD
                        kV = IntakeConstants.KV
                        kG = IntakeConstants.KG
                        GravityType = GravityTypeValue.Arm_Cosine
                    }
            }

        val topRollerConfig =
            TalonFXConfiguration().apply {
                CurrentLimits.apply {
                    SupplyCurrentLimit = IntakeConstants.ROLLER_SUPPLY_LIMIT
                    StatorCurrentLimit = IntakeConstants.ROLLER_STATOR_LIMIT
                }

                MotorOutput.apply {
                    NeutralMode = IntakeConstants.TOP_ROLLER_NEUTRAL_MODE
                    Inverted = IntakeConstants.TOP_ROLLER_INVERSION
                }

                Feedback.SensorToMechanismRatio = IntakeConstants.TOP_ROLLER_SENSOR_MECH_RATIO
            }

        val bottomRollerConfig =
            SparkMaxConfig().apply {
                inverted(IntakeConstants.BOTTOM_ROLLER_INVERSION)
                idleMode(SparkBaseConfig.IdleMode.kBrake)
                smartCurrentLimit(IntakeConstants.BOTTOM_ROLLER_SUPPLY_LIMIT)
            }
    }
}
