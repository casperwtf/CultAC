package ac.cult.cultac.bedrock.prediction.simulation.postmove;

import static org.junit.Assert.assertEquals;

import ac.cult.cultac.bedrock.prediction.world.BubbleColumnLayer;
import ac.cult.cultac.bedrock.prediction.world.BubbleColumnState;
import java.util.List;
import org.junit.Test;

public final class BedrockBubbleColumnMovementTest {
    @Test
    public void mixedBubbleColumnsRetainEachLayersDragDirection() {
        BubbleColumnState state =
                new BubbleColumnState(List.of(BubbleColumnLayer.inside(4, false), BubbleColumnLayer.inside(4, true)));

        assertEquals(0.03F, BedrockBubbleColumnMovement.velocityY(state, 0.0F), 1.0E-7F);
    }

    @Test
    public void aboveAndInsideLayersUseTheirOwnBedrockCaps() {
        BubbleColumnState upward =
                new BubbleColumnState(List.of(BubbleColumnLayer.inside(4, false), BubbleColumnLayer.above(5, false)));
        BubbleColumnState downward =
                new BubbleColumnState(List.of(BubbleColumnLayer.inside(4, true), BubbleColumnLayer.above(5, true)));

        assertEquals(0.8F, BedrockBubbleColumnMovement.velocityY(upward, 0.69F), 1.0E-7F);
        assertEquals(-0.33F, BedrockBubbleColumnMovement.velocityY(downward, -0.29F), 1.0E-7F);
    }

    @Test
    public void boatIsPushedOnlyByTheColumnBlocksItIsSubmergedIn() {
        BubbleColumnState surface = new BubbleColumnState(List.of(BubbleColumnLayer.above(-1, false)));
        BubbleColumnState submerged =
                new BubbleColumnState(List.of(BubbleColumnLayer.inside(-3, true), BubbleColumnLayer.inside(-2, true)));

        assertEquals(0.002432F, BedrockBubbleColumnMovement.boatVelocityY(surface, 0.002432F), 0.0F);
        assertEquals(0.02256F - 0.03F - 0.03F, BedrockBubbleColumnMovement.boatVelocityY(submerged, 0.02256F), 0.0F);
    }
}
