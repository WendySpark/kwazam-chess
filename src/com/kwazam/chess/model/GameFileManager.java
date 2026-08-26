package com.kwazam.chess.model;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes the plain-text save format. The format is deliberately
 * self-describing (a legend, then labelled sections) so a human opening the
 * file in a text editor can understand and even hand-edit it - not just a
 * dump of internal state.
 *
 * A subtlety most naive implementations miss: a Ram's *current* bounce
 * direction cannot be derived from the board alone (a Ram sitting in the
 * middle of the board could be heading either way depending on history), so
 * it is persisted explicitly in its own section.
 */
final class GameFileManager {

    private GameFileManager() {
    }

    static void save(GameModel model, File file) throws IOException {
        Board board = model.getBoard();
        try (PrintWriter out = new PrintWriter(new java.io.FileWriter(file))) {
            out.println("# Kwazam Chess save file");
            out.println("# Legend: uppercase = RED, lowercase = BLUE, . = empty");
            out.println("# R=Ram B=Biz T=Tor X=Xor S=Sau");
            out.println("CurrentTurn=" + model.getCurrentTurn());
            out.println("TurnCounter=" + model.getTurnCounter());
            out.println("Status=" + model.getStatus());
            out.println("Board:");
            for (int r = 0; r < board.getRows(); r++) {
                StringBuilder sb = new StringBuilder();
                for (int c = 0; c < board.getCols(); c++) {
                    Piece p = board.getPieceAt(new Position(r, c));
                    char ch = '.';
                    if (p != null) {
                        ch = p.getSymbol();
                        if (p.getColor() == PieceColor.BLUE) {
                            ch = Character.toLowerCase(ch);
                        }
                    }
                    if (c > 0) {
                        sb.append(' ');
                    }
                    sb.append(ch);
                }
                out.println(sb);
            }
            out.println("RamDirections:");
            for (Piece p : board.getAllPieces()) {
                if (p instanceof Ram) {
                    Ram ram = (Ram) p;
                    out.println(ram.getPosition().getRow() + "," + ram.getPosition().getCol()
                            + "=" + (ram.getDirection() == 1 ? "DOWN" : "UP"));
                }
            }
            out.println("END");
        }
    }

    static void load(GameModel model, File file) throws IOException {
        Board board = new Board();
        PieceColor currentTurn = PieceColor.BLUE;
        int turnCounter = 0;
        GameStatus status = GameStatus.IN_PROGRESS;

        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            List<int[]> ramDirections = new ArrayList<>(); // {row, col, direction}
            int row = 0;
            boolean readingBoard = false;
            boolean readingDirections = false;

            while ((line = in.readLine()) != null) {
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (line.equals("Board:")) {
                    readingBoard = true;
                    readingDirections = false;
                    row = 0;
                    continue;
                }
                if (line.equals("RamDirections:")) {
                    readingBoard = false;
                    readingDirections = true;
                    continue;
                }
                if (line.equals("END")) {
                    break;
                }
                if (line.startsWith("CurrentTurn=")) {
                    currentTurn = PieceColor.valueOf(line.substring("CurrentTurn=".length()).trim());
                } else if (line.startsWith("TurnCounter=")) {
                    turnCounter = Integer.parseInt(line.substring("TurnCounter=".length()).trim());
                } else if (line.startsWith("Status=")) {
                    status = GameStatus.valueOf(line.substring("Status=".length()).trim());
                } else if (readingBoard) {
                    String[] tokens = line.trim().split("\\s+");
                    for (int c = 0; c < tokens.length && c < Board.COLS; c++) {
                        char ch = tokens[c].charAt(0);
                        if (ch != '.') {
                            PieceColor color = Character.isUpperCase(ch) ? PieceColor.RED : PieceColor.BLUE;
                            board.placePiece(PieceFactory.createPiece(ch, color, new Position(row, c)));
                        }
                    }
                    row++;
                } else if (readingDirections) {
                    // format: row,col=DOWN|UP
                    String[] parts = line.split("=");
                    String[] rc = parts[0].split(",");
                    int r = Integer.parseInt(rc[0].trim());
                    int c = Integer.parseInt(rc[1].trim());
                    int dir = parts[1].trim().equals("DOWN") ? 1 : -1;
                    ramDirections.add(new int[] { r, c, dir });
                }
            }

            for (int[] rd : ramDirections) {
                Piece p = board.getPieceAt(new Position(rd[0], rd[1]));
                if (p instanceof Ram) {
                    board.placePiece(new Ram(p.getColor(), p.getPosition(), rd[2]));
                }
            }
        }

        model.restoreState(board, currentTurn, turnCounter, status, new ArrayList<>());
    }
}
