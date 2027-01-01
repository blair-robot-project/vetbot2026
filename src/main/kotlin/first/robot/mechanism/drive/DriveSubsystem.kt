package first.robot.mechanism.drive

import com.ctre.phoenix6.swerve.SwerveModule
import com.ctre.phoenix6.swerve.SwerveRequest
import first.robot.Constants.DriveConstants
import org.littletonrobotics.junction.Logger
import org.wpilib.command3.Command
import org.wpilib.command3.Mechanism
import org.wpilib.command3.sysid.SysIdRoutine
import org.wpilib.math.geometry.Pose2d
import org.wpilib.math.geometry.Rotation2d
import org.wpilib.math.kinematics.ChassisVelocities
import org.wpilib.math.kinematics.SwerveModulePosition
import org.wpilib.math.linalg.Matrix
import org.wpilib.math.numbers.N1
import org.wpilib.math.numbers.N3
import org.wpilib.smartdashboard.Field2d
import org.wpilib.sysid.SysIdRoutineLog
import org.wpilib.units.Units.Second
import org.wpilib.units.Units.Seconds
import org.wpilib.units.Units.Volts
import org.wpilib.units.measure.Voltage
import java.util.function.DoubleSupplier
import kotlin.math.abs

class DriveSubsystem(
    private val io: DriveIO,
) : Mechanism {
    private val inputs: DriveIOInputsAutoLogged = DriveIOInputsAutoLogged()
    private val field: Field2d = Field2d()
//            .apply {
//            SmartDashboard.putData("Field", this)
//        }

    val pose: Pose2d
        get() = inputs.Pose

    val robotRelativeSpeeds: ChassisVelocities
        get() = inputs.Velocity

    val fieldRelativeSpeeds: ChassisVelocities
        get() = inputs.Velocity.toFieldRelative(pose.rotation)

    val modulePositions: Array<SwerveModulePosition>
        get() = inputs.ModulePositions

    private val translationCharacterizationRequest = SwerveRequest.SysIdSwerveTranslation()
    private val brakeRequest = SwerveRequest.SwerveDriveBrake()
    private val alignModulesRequest = SwerveRequest.PointWheelsAt()

    fun periodic() {
        io.updateInputs(inputs)
        io.logModules(inputs)
        field.robotPose = pose

        Logger.processInputs("Drive", inputs)
    }

    fun setControl(request: SwerveRequest) {
        io.setControl(request)
    }

    fun resetOdometry(pose: Pose2d): Command =
        run { coroutine ->
            io.resetOdometry(pose)
        }.named("ResetOdometry")

    fun seedFieldCentric(pos: Rotation2d): Command =
        run { coroutine ->
            io.setOperatorPerspectiveForward(pos)
        }.named("seedFieldCentric")

    fun xLock(): Command =
        run { coroutine ->
            io.setControl(brakeRequest)
        }.named("X-LOCK")

    fun setStateStdDevs(visionMeasurementStdDevs: Matrix<N3, N1>) {
        io.setStateStdDevs(visionMeasurementStdDevs)
    }

    fun swerveRequestCommand(
        drive: DriveSubsystem,
        throttleSupplier: DoubleSupplier,
        strafeSupplier: DoubleSupplier,
        turnSupplier: DoubleSupplier,
        maxLinear: Double = DriveConstants.MAX_LINEAR_SPEED_METERS_PER_SEC,
        maxAngular: Double = DriveConstants.MAX_ANGULAR_SPEED_RADS_PER_SEC,
    ): Command {
        val request =
            SwerveRequest
                .FieldCentric()
                .withDeadband(maxLinear * DriveConstants.TRANSLATION_DEADBAND)
                .withRotationalDeadband(maxAngular * DriveConstants.ANGULAR_DEADBAND)
                .withDriveRequestType(SwerveModule.DriveRequestType.Velocity)

        fun squareIt(x: Double) = x * abs(x)

        return drive
            .runRepeatedly {
                drive.setControl(
                    request
                        .withVelocityX(squareIt(throttleSupplier.asDouble) * maxLinear)
                        .withVelocityY(squareIt(strafeSupplier.asDouble) * maxLinear)
                        .withRotationalRate(squareIt(turnSupplier.asDouble) * maxAngular),
                )
            }.named("swerveRequestCommand")
    }

    val sysIDTranslationRoutine =
        SysIdRoutine(
            SysIdRoutine.Config(
                Volts.per(Second).of(1.0), // default ramp rate (1 V/s)
                Volts.of(6.0), // dynamic step voltage
                Seconds.of(0.5), // default timeout (10 s)
            ) { state: SysIdRoutineLog.State ->
                Logger.recordOutput(
                    "SysIdTranslation_State",
                    state.toString(),
                )
            },
            SysIdRoutine.SysIdMechanism(
                { output: Voltage -> setControl(translationCharacterizationRequest.withVoltage(output)) },
                null,
                this,
            ),
        )
}
