package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerTurn;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A Rush Hour szabalyai szerinti alapertelmezett lepesellenorzo implementacio.
 */
public final class StandardMoveValidator implements MoveValidator {

    private static final Logger LOGGER = LoggerFactory.getLogger(StandardMoveValidator.class);

    @Override
    public boolean validateAndCheckExit(
            final Board board,
            final Move move,
            final PlayerTurn currentPlayer) throws InvalidMoveException {
        Objects.requireNonNull(board, "A tabla nem lehet null.");
        Objects.requireNonNull(move, "A lepes nem lehet null.");
        Objects.requireNonNull(currentPlayer, "A lepesen levo jatekos nem lehet null.");

        if (move.getSteps() <= 0) {
            throw new InvalidMoveException("A lepesszamnak legalabb 1-nek kell lennie.");
        }

        Vehicle vehicle = board.getVehicle(move.getVehicleId())
                .orElseThrow(() -> new InvalidMoveException(
                        "Nem talalhato '" + move.getVehicleId() + "' azonositoju jarmu a tablan."));

        Direction direction = move.getDirection();
        if (!vehicle.getOrientation().allows(direction)) {
            throw new InvalidMoveException(
                    "A(z) " + vehicle.getId() + " jarmu csak "
                            + (vehicle.getOrientation() == Orientation.HORIZONTAL
                            ? "vizszintesen (balra/jobbra)"
                            : "fuggolegesen (fel/le)")
                            + " mozoghat.");
        }

        Direction exitDirection = resolveExitDirection(vehicle);
        boolean movingTowardExit = exitDirection != null && direction == exitDirection;

        for (int step = 1; step <= move.getSteps(); step++) {
            Position leadingCell = computeLeadingCell(vehicle, direction, step);

            if (!board.isInside(leadingCell)) {
                if (movingTowardExit) {
                    validateExitOwnership(vehicle, currentPlayer);
                    LOGGER.debug("A(z) {} celjarmu kilepett a tablarol.", vehicle.getId());
                    return true;
                }
                throw new InvalidMoveException(
                        "A(z) " + vehicle.getId() + " jarmu nem lephet ki a tablarol: "
                                + leadingCell);
            }

            if (board.isOccupied(leadingCell)) {
                char blockerId = board.getVehicleAt(leadingCell)
                        .map(Vehicle::getId)
                        .orElse('?');
                throw new InvalidMoveException(
                        "Utkozes: a(z) " + blockerId + " jarmu elallja az utat a(z) "
                                + leadingCell + " mezon.");
            }

            if (movingTowardExit && isOnExitBorder(board, leadingCell, direction)) {
                validateExitOwnership(vehicle, currentPlayer);
                LOGGER.debug("A(z) {} celjarmu elerte a kijaratot.", vehicle.getId());
                return true;
            }
        }

        return false;
    }

    private Direction resolveExitDirection(final Vehicle vehicle) {
        if (!vehicle.isTarget()) {
            return null;
        }
        return PlayerTurn.findByTargetVehicle(vehicle.getId())
                .map(PlayerTurn::getExitDirection)
                .orElse(vehicle.getOrientation() == Orientation.HORIZONTAL
                        ? Direction.RIGHT
                        : Direction.DOWN);
    }

    private void validateExitOwnership(final Vehicle vehicle, final PlayerTurn currentPlayer)
            throws InvalidMoveException {
        Optional<PlayerTurn> owner = PlayerTurn.findByTargetVehicle(vehicle.getId());
        if (owner.isPresent() && owner.get() != currentPlayer) {
            throw new InvalidMoveException(
                    "Csak a sajat celjarmuvedet ('" + currentPlayer.getTargetVehicleId()
                            + "') juttathatod ki a kijaraton.");
        }
    }

    private Position computeLeadingCell(
            final Vehicle vehicle,
            final Direction direction,
            final int step) {
        int row = vehicle.getPosition().getRow();
        int col = vehicle.getPosition().getCol();
        int length = vehicle.getLength();

        return switch (direction) {
            case UP -> new Position(row - step, col);
            case DOWN -> new Position(row + length - 1 + step, col);
            case LEFT -> new Position(row, col - step);
            case RIGHT -> new Position(row, col + length - 1 + step);
        };
    }

    private boolean isOnExitBorder(
            final Board board,
            final Position leadingCell,
            final Direction direction) {
        return switch (direction) {
            case RIGHT -> leadingCell.getCol() == board.getCols() - 1;
            case LEFT -> leadingCell.getCol() == 0;
            case DOWN -> leadingCell.getRow() == board.getRows() - 1;
            case UP -> leadingCell.getRow() == 0;
        };
    }
}