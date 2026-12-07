import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;
import java.util.stream.StreamSupport;

public class KillAura extends Module {

    private final NumberSetting range = addSetting(new NumberSetting("Range", 3.6, 1.0, 6.0));
    private final NumberSetting wallRange = addSetting(new NumberSetting("WallRange", 0.0, 0.0, 6.0));
    private final ModeSetting priority = addSetting(new ModeSetting("Priority", "Distance", "Distance", "Health", "Angle"));
    private final BooleanSetting players = addSetting(new BooleanSetting("Players", true));
    private final BooleanSetting hostiles = addSetting(new BooleanSetting("Hostiles", true));
    private final BooleanSetting passives = addSetting(new BooleanSetting("Passives", false));
    private final BooleanSetting throughWalls = addSetting(new BooleanSetting("ThroughWalls", false));
    private final ModeSetting rotationMode = addSetting(new ModeSetting("Rotation", "Silent", "None", "Silent", "Visible"));
    private final NumberSetting fov = addSetting(new NumberSetting("FOV", 180, 30, 360));
    private final ModeSetting attackMode = addSetting(new ModeSetting("AttackMode", "Cooldown", "Cooldown", "CPS"));
    private final NumberSetting minCps = addSetting(new NumberSetting("MinCPS", 8, 1, 20));
    private final NumberSetting maxCps = addSetting(new NumberSetting("MaxCPS", 12, 1, 20));
    private final NumberSetting cooldown = addSetting(new NumberSetting("Cooldown", 0.9, 0.1, 1.0));
    private final BooleanSetting onlyCrits = addSetting(new BooleanSetting("OnlyCrits", false));
    private final BooleanSetting keepSprint = addSetting(new BooleanSetting("KeepSprint", true));
    private final BooleanSetting swing = addSetting(new BooleanSetting("Swing", true));

    private LivingEntity target;
    private long lastAttackTime;
    private float silentYaw, silentPitch;

    public KillAura() {
        super("KillAura", "Automatically attacks entities", Category.COMBAT);
    }

    @Override
    public void onEnable() {
        target = null;
        lastAttackTime = 0;
        if (mc.player != null) {
            silentYaw = mc.player.getYaw();
            silentPitch = mc.player.getPitch();
        }
    }

    @Override
    public void onDisable() {
        target = null;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.player.isDead() || mc.currentScreen != null) return;

        target = findTarget();
        if (target == null) return;

        updateRotations();

        if (canAttack()) {
            doAttack();
        }
    }

    private LivingEntity findTarget() {
        double maxRange = Math.max(range.getValue(), wallRange.getValue());

        List<LivingEntity> list = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e instanceof LivingEntity)
                .map(e -> (LivingEntity) e)
                .filter(this::isValid)
                .filter(e -> mc.player.squaredDistanceTo(e) <= maxRange * maxRange)
                .toList();

        if (list.isEmpty()) return null;

        Comparator<LivingEntity> cmp = switch (priority.getValue()) {
            case "Health" -> Comparator.comparingDouble(LivingEntity::getHealth);
            case "Angle" -> Comparator.comparingDouble(this::angleTo);
            default -> Comparator.comparingDouble(e -> mc.player.squaredDistanceTo(e));
        };

        return list.stream().min(cmp).orElse(null);
    }

    private boolean isValid(LivingEntity e) {
        if (e == null || e == mc.player || !e.isAlive()) return false;

        if (e instanceof PlayerEntity p) {
            if (!players.getValue()) return false;
            if (p.isCreative() || p.isSpectator()) return false;
        } else if (e instanceof HostileEntity) {
            if (!hostiles.getValue()) return false;
        } else if (e instanceof PassiveEntity) {
            if (!passives.getValue()) return false;
        } else return false;

        boolean canSee = mc.player.canSee(e);
        if (!canSee && !throughWalls.getValue()) return false;

        double dist = mc.player.distanceTo(e);
        if (canSee && dist > range.getValue()) return false;
        if (!canSee && dist > wallRange.getValue()) return false;

        if (fov.getValue() < 360 && angleTo(e) > fov.getValue() / 2.0) return false;

        return true;
    }

    private double angleTo(LivingEntity e) {
        Vec3d eye = mc.player.getEyePos();
        Vec3d center = e.getBoundingBox().getCenter();
        Vec3d diff = center.subtract(eye).normalize();

        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();
        Vec3d look = new Vec3d(
                -Math.sin(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)),
                -Math.sin(Math.toRadians(pitch)),
                Math.cos(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch))
        ).normalize();

        double dot = MathHelper.clamp(look.dotProduct(diff), -1.0, 1.0);
        return Math.toDegrees(Math.acos(dot));
    }

    private void updateRotations() {
        if (target == null) return;

        Vec3d eye = mc.player.getEyePos();
        Vec3d aim = target.getBoundingBox().getCenter();

        double dx = aim.x - eye.x;
        double dy = aim.y - eye.y;
        double dz = aim.z - eye.z;
        double dist = Math.sqrt(dx * dx + dz * dz);

        silentYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        silentPitch = (float) -Math.toDegrees(Math.atan2(dy, dist));
        silentPitch = MathHelper.clamp(silentPitch, -90f, 90f);

        if (rotationMode.is("Visible")) {
            mc.player.setYaw(silentYaw);
            mc.player.setPitch(silentPitch);
        }
    }

    private boolean canAttack() {
        if (onlyCrits.getValue()) {
            boolean crit = !mc.player.isOnGround() && mc.player.fallDistance > 0
                    && !mc.player.isClimbing() && !mc.player.isTouchingWater();
            if (!crit) return false;
        }

        if (attackMode.is("Cooldown")) {
            return mc.player.getAttackCooldownProgress(0.5f) >= cooldown.getFloat();
        } else {
            long now = System.currentTimeMillis();
            double minD = 1000.0 / maxCps.getValue();
            double maxD = 1000.0 / minCps.getValue();
            double delay = minD + Math.random() * (maxD - minD);
            return now - lastAttackTime >= delay;
        }
    }

    private void doAttack() {
        float oldYaw = mc.player.getYaw();
        float oldPitch = mc.player.getPitch();

        if (rotationMode.is("Silent")) {
            mc.player.setYaw(silentYaw);
            mc.player.setPitch(silentPitch);
        }

        mc.interactionManager.attackEntity(mc.player, target);
        if (swing.getValue()) mc.player.swingHand(Hand.MAIN_HAND);

        if (rotationMode.is("Silent")) {
            mc.player.setYaw(oldYaw);
            mc.player.setPitch(oldPitch);
        }

        lastAttackTime = System.currentTimeMillis();
        if (!keepSprint.getValue()) mc.player.setSprinting(false);
    }

    @Override
    public void onHudRender(DrawContext context, float tickDelta) {
        if (target != null) {
            context.drawTextWithShadow(mc.textRenderer, "Target: " + target.getName().getString(), 10, 10, 0xFF00CED1);
        }
    }
}
