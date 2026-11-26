package net.kindling.monsoon.impl.module;

import foundry.veil.api.quasar.emitters.module.ForceParticleModule;
import foundry.veil.api.quasar.particle.QuasarParticle;

public final class AccretionDiscModule implements ForceParticleModule {
    private final double orbitSpeed;
    private final double orbitResponse;
    private final double inwardStrength;
    private final double verticalStrength;
    private final double verticalDamping;
    private final double range;
    private float strength;

    public AccretionDiscModule(
            double orbitSpeed,
            double orbitResponse,
            double inwardStrength,
            double verticalStrength,
            double verticalDamping,
            double range,
            float strength
    ) {
        this.orbitSpeed = orbitSpeed;
        this.orbitResponse = orbitResponse;
        this.inwardStrength = inwardStrength;
        this.verticalStrength = verticalStrength;
        this.verticalDamping = verticalDamping;
        this.range = range;
        this.strength = strength;
    }

    @Override
    public void applyForce(QuasarParticle particle) {
        var position = particle.getPosition();
        var velocity = particle.getVelocity();
        var center = particle.getEmitter().getPosition();

        double dx = position.x - center.x;
        double dy = position.y - center.y;
        double dz = position.z - center.z;

        double radiusSquared = dx * dx + dz * dz;

        if (radiusSquared < 1.0E-8 || radiusSquared > range * range) {
            velocity.y += -dy * verticalStrength * strength;
            velocity.y *= verticalDamping;
            return;
        }

        double radius = Math.sqrt(radiusSquared);
        double nx = dx / radius;
        double nz = dz / radius;

        double tangentX = -nz;
        double tangentZ = nx;

        velocity.x += (tangentX * orbitSpeed - velocity.x)
                * orbitResponse * strength;
        velocity.z += (tangentZ * orbitSpeed - velocity.z)
                * orbitResponse * strength;

        double radialForce = inwardStrength * strength;
        velocity.x -= nx * radialForce;
        velocity.z -= nz * radialForce;

        velocity.y += -dy * verticalStrength * strength;
        velocity.y *= verticalDamping;
    }

    @Override
    public void setStrength(float strength) {
        this.strength = strength;
    }
}