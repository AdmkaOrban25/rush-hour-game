package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.PlayerTurn;

/**
 * A jarmulepesek szabalyossagat ellenorzo strategia interfesz (Strategy minta).
 */
public interface MoveValidator {

    /**
     * Ellenorzi, hogy a megadott lepes szabalyos-e az aktualis tablan a soron levo jatekos
     * szamara, es jelzi, ha a lepes a jatekos celjarmuvenek kijutasahoz vezet.
     *
     * @param board az aktualis jatektabla
     * @param move a vizsgalt lepes
     * @param currentPlayer a jelenleg lepesen levo jatekos
     * @return igaz, ha a mozgatott celjarmu a lepes soran eleri a sajat kijaratat
     * @throws InvalidMoveException ha a lepes szabalyellenes
     */
    boolean validateAndCheckExit(Board board, Move move, PlayerTurn currentPlayer)
            throws InvalidMoveException;
}