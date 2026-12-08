package rpg.world;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import rpg.entity.Player;

/**
 * Tests for WeaponPickup.isTouching. The player is 28 px and the pickup 24 px wide,
 * so the boxes overlap while the centres are less than 26 px apart on both axes.
 */
class WeaponPickupTest {

    private final WeaponPickup pickup = new WeaponPickup(480, 200, null);

    @Test
    void thePlayerStandingOnThePickupTouchesIt() {
        assertTrue(pickup.isTouching(new Player(480, 200, null)));
    }

    @Test
    void boxesOverlappingAtTheEdgeTouch() {
        assertTrue(pickup.isTouching(new Player(505, 200, null)));
        assertTrue(pickup.isTouching(new Player(480, 175, null)));
        assertTrue(pickup.isTouching(new Player(505, 225, null)));
    }

    @Test
    void boxesThatOnlyMeetAtTheEdgeDoNotTouch() {
        assertFalse(pickup.isTouching(new Player(506, 200, null)));
        assertFalse(pickup.isTouching(new Player(480, 226, null)));
    }

    @Test
    void closeOnOneAxisButFarOnTheOtherDoesNotTouch() {
        assertFalse(pickup.isTouching(new Player(480, 300, null)));
        assertFalse(pickup.isTouching(new Player(600, 200, null)));
    }

    @Test
    void thePlayerStartDoesNotTouchTheWeapon() {
        // Rooms place the weapon at (480, 200); the player starts in the centre of the window.
        assertFalse(pickup.isTouching(new Player(480, 320, null)));
    }
}
