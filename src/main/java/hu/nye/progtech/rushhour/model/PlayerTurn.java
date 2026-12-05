package hu.nye.progtech.rushhour.model;

import java.util.Optional;

/**
 * A ketjatekosos Rush Hour jatekban az aktualisan lepo jatekost, celjarmuvet
 * es sajat kijarati iranyat reprezentalo enum.
 */
public enum PlayerTurn {

    /** Elso jatekos, celjarmuve az 'A' (vizszintes kijarat jobbra). */
    PLAYER_ONE(1, 'A', Direction.RIGHT),

    /** Masodik jatekos, celjarmuve a 'B' (fuggoleges kijarat lefele). */
    PLAYER_TWO(2, 'B', Direction.DOWN);

    private final int playerNumber;
    private final char targetVehicleId;
    private final Direction exitDirection;

    PlayerTurn(final int playerNumber, final char targetVehicleId, final Direction exitDirection) {
        this.playerNumber = playerNumber;
        this.targetVehicleId = targetVehicleId;
        this.exitDirection = exitDirection;
    }

    /**
     * Visszaadja a jatekos sorszamat (1 vagy 2).
     *
     * @return a jatekos sorszama
     */
    public int getPlayerNumber() {
        return playerNumber;
    }

    /**
     * Visszaadja a jatekoshoz tartozo celjarmu betujelet.
     *
     * @return 'A' vagy 'B'
     */
    public char getTargetVehicleId() {
        return targetVehicleId;
    }

    /**
     * Visszaadja a jatekos kijaratanak iranyat.
     *
     * @return a kijarat iranya
     */
    public Direction getExitDirection() {
        return exitDirection;
    }

    /**
     * Megadja, hogy a megadott celjarmu ehhez a jatekoshoz tartozik-e.
     *
     * @param vehicleId a vizsgalt jarmu azonositoja
     * @return igaz, ha ez a jatekos celjarmuve
     */
    public boolean ownsTargetVehicle(final char vehicleId) {
        return Character.toUpperCase(vehicleId) == targetVehicleId;
    }

    /**
     * Megkeresi a megadott celjarmuhoz tartozo jatekost.
     *
     * @param vehicleId a celjarmu azonositoja
     * @return a tulajdonos jatekos, vagy ures Optional
     */
    public static Optional<PlayerTurn> findByTargetVehicle(final char vehicleId) {
        for (PlayerTurn turn : values()) {
            if (turn.ownsTargetVehicle(vehicleId)) {
                return Optional.of(turn);
            }
        }
        return Optional.empty();
    }

    /**
     * Visszaadja a masik (kovetkezo) jatekost.
     *
     * @return az ellenfel PlayerTurn erteke
     */
    public PlayerTurn other() {
        return this == PLAYER_ONE ? PLAYER_TWO : PLAYER_ONE;
    }
}