package first.robot.mechanism.drive

import com.ctre.phoenix6.Utils
import com.ctre.phoenix6.configs.CANcoderConfiguration
import com.ctre.phoenix6.configs.Pigeon2Configuration
import com.ctre.phoenix6.configs.TalonFXConfiguration
import com.ctre.phoenix6.configs.TalonFXSConfiguration
import com.ctre.phoenix6.swerve.SwerveDrivetrainConstants
import com.ctre.phoenix6.swerve.SwerveModuleConstants
import first.robot.Constants
import org.wpilib.math.geometry.Pose2d
import org.wpilib.math.geometry.Rotation2d
import org.wpilib.system.Notifier
import org.wpilib.system.RobotController

class DriveIOSim(
    driveConstants: SwerveDrivetrainConstants<Pigeon2Configuration>,
    moduleConstants: Array<SwerveModuleConstants<TalonFXConfiguration, TalonFXSConfiguration, CANcoderConfiguration>>,
) : DriveIOHardware(driveConstants, moduleConstants) {

    private var lastSimTime = Utils.getCurrentTimeSeconds()

    private val simNotifier =
        Notifier {
            val now = Utils.getCurrentTimeSeconds()
            val dt = now - lastSimTime
            lastSimTime = now

            updateSimState(dt, RobotController.getBatteryVoltage())
        }

    init {
        registerTelemetry { state -> telemetryConsumer.accept(state) }
        super.resetPose(Pose2d(4.35, 0.45, Rotation2d(1.5)))
        simNotifier.startPeriodic(1.0 / Constants.DriveConstants.ODOMETRY_LOOP_HZ)
    }

    override fun resetOdometry(pose: Pose2d) {
        super.resetOdometry(pose)
    }


}
