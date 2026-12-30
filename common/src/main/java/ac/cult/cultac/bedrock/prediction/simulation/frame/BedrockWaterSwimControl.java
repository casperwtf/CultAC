package ac.cult.cultac.bedrock.prediction.simulation.frame;

import ac.cult.cultac.bedrock.prediction.geometry.Vec3d;
import ac.cult.cultac.bedrock.prediction.input.BedrockInputFrame;
import ac.cult.cultac.bedrock.prediction.input.BedrockInputIntent;
import ac.cult.cultac.bedrock.prediction.world.BedrockMovementContext;

final class BedrockWaterSwimControl {
    private static final float LOOK_DOWN_THRESHOLD = -0.2F;
    private static final float LOOK_DOWN_REDUCER = 0.085F;
    private static final float LOOK_REDUCER = 0.06F;

    private BedrockWaterSwimControl() {}

    static boolean applies(BedrockFrameFacts frameFacts, BedrockInputFrame frame) {
        // The vanilla swim-control system includes the water flag, excludes
        // the jumping flag, then gates on the actor-swimming helper.
        return frameFacts.inWater() && !frame.jumping() && frameFacts.swimming().actorStateAfterActions();
    }

    static Vec3d lookAdjustedVelocity(
            Vec3d velocity,
            BedrockInputFrame frame,
            BedrockInputIntent intent,
            BedrockMovementContext context,
            BedrockHeadBlock headBlock) {
        float lookY = BedrockMath.lookDirectionY(frame.pitch());
        float reducer =
                context.movementAbilityFlying() ? 1.3F : lookY < LOOK_DOWN_THRESHOLD ? LOOK_DOWN_REDUCER : LOOK_REDUCER;
        if (zeroesUpwardLookVelocity(lookY, intent, context, headBlock)) {
            return new Vec3d(velocity.x(), 0.0D, velocity.z());
        }
        return lookAdjustedVelocity(velocity, lookY, reducer);
    }

    // An upward look lifts a swimmer only while the block at the head is itself a liquid. The water a waterlogged
    // block, kelp or seagrass holds does not count, though the head is in water there.
    private static boolean zeroesUpwardLookVelocity(
            float lookY, BedrockInputIntent intent, BedrockMovementContext context, BedrockHeadBlock headBlock) {
        if (lookY <= 0.0F || headBlock == BedrockHeadBlock.LIQUID) {
            return false;
        }
        // A flying swimmer stops only with the head in air, and not while descending.
        return !context.movementAbilityFlying()
                || headBlock == BedrockHeadBlock.AIR && !BedrockLiquidVerticalMovement.descendInput(intent);
    }

    private static Vec3d lookAdjustedVelocity(Vec3d velocity, float lookY, float reducer) {
        float velocityY = (float) velocity.y();
        return new Vec3d(velocity.x(), velocityY + (lookY - velocityY) * reducer, velocity.z());
    }
}
