package dev.createmechanicaldrive.content.stirling_engine;

/**
 * Added to every Create kinetic block entity by KineticBlockEntityMixin, so
 * flywheels of other mods get the same spin-up as the Stirling Engine Flywheel.
 */
public interface FlywheelInertiaHolder {

    FlywheelInertia mechanicalDrive$getFlywheelInertia();
}
