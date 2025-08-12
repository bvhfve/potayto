package com.bvhfve.potayto.movement;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/**
 * Handles entity collisions during Floatater smooth movement.
 * Adapted from MovingElevators' ElevatorCollisionHandler.
 */
public class FloataterCollisionHandler {
    
    public static void handleEntityCollisions(World world, Box bounds, List<Box> boundingBoxes, Vec3d position, Vec3d motion) {
        bounds = bounds.offset(position);
        bounds = new Box(
            bounds.minX, 
            bounds.minY + Math.min(0, motion.y), 
            bounds.minZ, 
            bounds.maxX, 
            bounds.maxY + Math.max(0, motion.y), 
            bounds.maxZ
        );
        bounds = bounds.expand(2);
        
        List<? extends Entity> entities = world.getOtherEntities(null, bounds, FloataterCollisionHandler::canCollideWith);
        
        for (Entity entity : entities) {
            // Handle horizontal collisions
            for (Box box : boundingBoxes) {
                box = box.offset(position);
                handleHorizontalCollision(entity, box);
            }
            
            // Handle vertical collisions
            for (Box box : boundingBoxes) {
                box = box.offset(position);
                handleVerticalCollision(entity, box, motion);
            }
        }
    }
    
    private static void handleHorizontalCollision(Entity entity, Box box) {
        Vec3d entityPos = entity.getPos();
        Vec3d oldEntityPos = new Vec3d(entity.prevX, entity.prevY, entity.prevZ);
        Vec3d entityMotion = entityPos.subtract(oldEntityPos);
        Box entityBox = entity.getBoundingBox().contract(1E-7d);
        Box oldEntityBox = entity.getBoundingBox().contract(1E-7d).offset(-entityMotion.x, 0, -entityMotion.z);
        
        if (oldEntityBox.maxY > box.minY && oldEntityBox.minY < box.maxY) {
            if (oldEntityBox.maxX > box.minX && oldEntityBox.minX < box.maxX) {
                if (oldEntityBox.maxZ < box.minZ && entityBox.maxZ > box.minZ) {
                    entity.setPosition(entityPos.x, entityPos.y, box.minZ - entity.getWidth() / 2);
                    entity.setVelocity(entity.getVelocity().x, entity.getVelocity().y, 0);
                } else if (oldEntityBox.minZ > box.maxZ && entityBox.minZ < box.maxZ) {
                    entity.setPosition(entityPos.x, entityPos.y, box.maxZ + entity.getWidth() / 2);
                    entity.setVelocity(entity.getVelocity().x, entity.getVelocity().y, 0);
                }
            } else if (oldEntityBox.maxZ > box.minZ && oldEntityBox.minZ < box.maxZ) {
                if (oldEntityBox.maxX < box.minX && entityBox.maxX > box.minX) {
                    entity.setPosition(box.minX - entity.getWidth() / 2, entityPos.y, entityPos.z);
                    entity.setVelocity(0, entity.getVelocity().y, entity.getVelocity().z);
                } else if (oldEntityBox.minX > box.maxX && entityBox.minX < box.maxX) {
                    entity.setPosition(box.maxX + entity.getWidth() / 2, entityPos.y, entityPos.z);
                    entity.setVelocity(0, entity.getVelocity().y, entity.getVelocity().z);
                }
            }
        }
    }
    
    private static void handleVerticalCollision(Entity entity, Box box, Vec3d motion) {
        Box newBox = box.offset(motion);
        boolean movingUp = motion.y > 0;
        
        Vec3d entityPos = entity.getPos();
        Vec3d oldEntityPos = new Vec3d(entity.prevX, entity.prevY, entity.prevZ);
        Vec3d entityMotion = entityPos.subtract(oldEntityPos);
        Box entityBox = entity.getBoundingBox().contract(1E-7d);
        Box oldEntityBox = entity.getBoundingBox().contract(1E-7d).offset(-entityMotion.x, -entityMotion.y, -entityMotion.z);
        
        if (oldEntityBox.maxX > box.minX && oldEntityBox.minX < box.maxX && 
            oldEntityBox.maxZ > box.minZ && oldEntityBox.minZ < box.maxZ) {
            
            if (oldEntityBox.maxY < box.minY && entityBox.maxY > newBox.minY) {
                // Entity is below the moving platform and getting pushed up
                entity.setPosition(entityPos.x, newBox.minY - entity.getHeight(), entityPos.z);
                entity.setVelocity(entity.getVelocity().x, 0, entity.getVelocity().z);
            } else if (oldEntityBox.minY > box.maxY && 
                      (entityBox.minY < newBox.maxY || (!movingUp && canPullEntity(entity) && 
                       oldEntityBox.minY > box.maxY && oldEntityBox.minY < box.maxY + 0.1))) {
                
                // Entity is on top of the moving platform
                entity.setPosition(entityPos.x, newBox.maxY, entityPos.z);
                entity.setVelocity(entity.getVelocity().x, 0, entity.getVelocity().z);
                
                entity.setOnGround(true);
                
                // Handle fall damage
                if (!(entity instanceof LivingEntity) || !shouldCancelFallDamage((LivingEntity)entity)) {
                    entity.handleFallDamage(entity.fallDistance, 1, entity.getDamageSources().fall());
                }
                entity.fallDistance = 0;
                
                // TODO: Add packet for client sync if needed
                // Similar to MovingElevators' PacketOnElevator
            }
        }
    }
    
    private static boolean canCollideWith(Entity entity) {
        return !entity.isSpectator() && 
               !entity.noClip && 
               !entity.hasVehicle() && 
               entity.getPistonBehavior() == net.minecraft.block.piston.PistonBehavior.NORMAL;
    }
    
    private static boolean canPullEntity(Entity entity) {
        return entity.getVelocity().y <= 0 && !entity.hasNoGravity();
    }
    
    private static boolean shouldCancelFallDamage(LivingEntity entity) {
        // TODO: Implement fall damage cancellation logic similar to MovingElevators
        // This would track entities that have been on moving platforms recently
        return false;
    }
}