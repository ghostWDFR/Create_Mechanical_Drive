package dev.createmechanicaldrive.content.stirling_engine;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

/**
 * Spin-up of a flywheel's heavy rim. The rim lags behind the shaft, so a
 * flywheel only pays out its stress bonus after it has had time to spin up.
 *
 * <p>Shared by the Stirling Engine Flywheel and by flywheels of other mods
 * (Create's own flywheel and anything in the {@code mechanical_drive:flywheels}
 * tag), so every flywheel behaves the same.
 */
public final class FlywheelInertia {

    public static final float MINIMUM_RPM =
            64.0F;

    private static final float DRIVE_ACCELERATION =
            0.6F;

    private static final float COAST_DECELERATION =
            0.35F;

    private static final float ACCELERATION_RESPONSE =
            0.03F;

    private static final String SPEED_TAG =
            "FlywheelSpeed";

    private static final String ACCELERATION_TAG =
            "FlywheelAcceleration";

    private float speed;

    private float acceleration;

    /** Advances the rim one tick towards the shaft speed. */
    public void tick(float targetSpeed) {
        float difference =
                targetSpeed
                        - speed;

        float desiredAcceleration;

        if (
                Math.abs(difference) < 0.001F
        ) {
            desiredAcceleration =
                    0.0F;
        } else if (
                Math.abs(targetSpeed) < 0.001F
        ) {
            desiredAcceleration =
                    -Math.signum(speed)
                            * COAST_DECELERATION;

            if (
                    Math.signum(acceleration)
                            == Math.signum(speed)
            ) {
                acceleration =
                        0.0F;
            }
        } else {
            desiredAcceleration =
                    Math.signum(difference)
                            * DRIVE_ACCELERATION;
        }

        acceleration =
                Mth.approach(
                        acceleration,
                        desiredAcceleration,
                        ACCELERATION_RESPONSE
                );

        float nextSpeed =
                speed
                        + acceleration;

        if (
                difference > 0.0F
                        && nextSpeed > targetSpeed
        ) {
            nextSpeed =
                    targetSpeed;

            acceleration =
                    0.0F;
        } else if (
                difference < 0.0F
                        && nextSpeed < targetSpeed
        ) {
            nextSpeed =
                    targetSpeed;

            acceleration =
                    0.0F;
        }

        speed =
                nextSpeed;

        if (
                Math.abs(targetSpeed) < 0.001F
                        && Math.abs(speed) < 0.01F
        ) {
            speed =
                    0.0F;

            acceleration =
                    0.0F;
        }
    }

    public float getSpeed() {
        return speed;
    }

    /** 0..1: how much of the flywheel bonus the rim currently provides. */
    public float getEfficiency(float shaftSpeed) {
        shaftSpeed =
                Math.abs(
                        shaftSpeed
                );

        float outerSpeed =
                Math.abs(
                        speed
                );

        if (
                shaftSpeed < MINIMUM_RPM
                        || outerSpeed < MINIMUM_RPM
        ) {
            return 0.0F;
        }

        if (
                shaftSpeed <= MINIMUM_RPM
        ) {
            return outerSpeed >= shaftSpeed
                    ? 1.0F
                    : 0.0F;
        }

        return Mth.clamp(
                (outerSpeed - MINIMUM_RPM)
                        / (shaftSpeed - MINIMUM_RPM),
                0.0F,
                1.0F
        );
    }

    public void write(CompoundTag tag) {
        tag.putFloat(
                SPEED_TAG,
                speed
        );

        tag.putFloat(
                ACCELERATION_TAG,
                acceleration
        );
    }

    public void read(CompoundTag tag) {
        speed =
                tag.getFloat(
                        SPEED_TAG
                );

        acceleration =
                tag.getFloat(
                        ACCELERATION_TAG
                );
    }
}
