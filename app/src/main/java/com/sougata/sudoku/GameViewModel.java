package com.sougata.sudoku;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;

import androidx.lifecycle.ViewModel;

import com.sougata.Constants;
import com.sougata.GlobalStore;
import com.sougata.HelperFunctions;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Holds active Sudoku game state, move history (Undo stack), and process-death restoration logic.
 */
public class GameViewModel extends ViewModel {

    private static final int MAX_UNDO_STEPS = 100;

    public static class MoveSnapshot {
        public final int[][] boardState;
        public final int[][][] notes;
        public final int selectedRow;
        public final int selectedCol;

        MoveSnapshot(int[][] boardState, int[][][] notes, int selectedRow, int selectedCol) {
            this.boardState = deepCopy2D(boardState);
            this.notes = deepCopy3D(notes);
            this.selectedRow = selectedRow;
            this.selectedCol = selectedCol;
        }
    }

    private final Deque<MoveSnapshot> undoStack = new ArrayDeque<>();
    private final Map<Integer, Integer> numberCounts = new HashMap<>();
    private final Pos currSelectedCell = new Pos(-1, -1);

    private boolean initialized = false;
    private long gameId = -1L;
    private int difficulty;
    private int mistakes;
    private int currentLevel;
    private int timer;
    private int hintCount;
    private int prevSelectedNum = -1;
    private float advanceNoteCount;
    private String difficultyName;
    private int[][] answer;
    private int[][] question;
    private int[][] currentBoardState;
    private int[][][] notes;
    private boolean isPopupOpened = false;
    private boolean isNotesEnabled = false;
    private boolean isGameOver = false;

    /**
     * Initializes game state from GlobalStore, or restores from SQLite if GlobalStore was cleared
     * after process death. Returns false if no valid game could be loaded.
     */
    public boolean ensureLoaded(Context context, Database db, long requestedGameId) {
        if (initialized && question != null && answer != null && currentBoardState != null) {
            return true;
        }
        GlobalStore globalStore = GlobalStore.getInstance();
        if (globalStore.getBoard() == null
                || globalStore.getSolution() == null
                || globalStore.getCurrentBoardState() == null) {
            if (!restoreFromDatabase(context, db, globalStore, requestedGameId)) {
                return false;
            }
        }

        this.gameId = globalStore.getId();
        this.difficulty = globalStore.getDifficulty();
        this.difficultyName = globalStore.getDifficultyName();
        this.mistakes = globalStore.getMistakes();
        this.answer = globalStore.getSolution();
        this.question = globalStore.getBoard();
        this.notes = globalStore.getNotes() != null
                ? globalStore.getNotes()
                : new int[Constants.GRID_SIZE][Constants.GRID_SIZE][Constants.GRID_SIZE];
        this.currentBoardState = globalStore.getCurrentBoardState();
        this.timer = globalStore.getTimer();
        this.currentLevel = globalStore.getCurrentLevel();
        this.hintCount = globalStore.getHintsCount();
        this.advanceNoteCount = globalStore.getAdvanceNoteCount();
        countNumbers();
        this.initialized = true;
        return true;
    }

    private boolean restoreFromDatabase(Context context, Database db, GlobalStore globalStore, long requestedGameId) {
        restorePreferences(context, globalStore);
        long idToLoad = requestedGameId > 0 ? requestedGameId : globalStore.getId();
        try (Cursor cursor = idToLoad > 0 ? db.getGameById(idToLoad) : db.getOngoingMatch()) {
            if (!cursor.moveToFirst()) {
                return false;
            }
            globalStore.setId(cursor.getLong(0));
            globalStore.setCurrentLevel(cursor.getInt(1));
            globalStore.setDifficulty(cursor.getInt(2));
            globalStore.setDifficultyName(cursor.getString(3));
            globalStore.setTimer(cursor.getInt(4));
            globalStore.setCurrentBoardState(HelperFunctions.parseTwoDimArray(cursor.getString(5)));
            globalStore.setBoard(HelperFunctions.parseTwoDimArray(cursor.getString(6)));
            globalStore.setSolution(HelperFunctions.parseTwoDimArray(cursor.getString(7)));
            globalStore.setHints(cursor.getInt(8));
            globalStore.setMistakes(cursor.getInt(9));
            globalStore.setType(cursor.getString(10));
            String notesStr = cursor.getString(14);
            globalStore.setNotes(notesStr == null || notesStr.equals("0")
                    ? new int[Constants.GRID_SIZE][Constants.GRID_SIZE][Constants.GRID_SIZE]
                    : HelperFunctions.parseThreeDimArr(notesStr));
            return true;
        }
    }

    private void restorePreferences(Context context, GlobalStore globalStore) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        globalStore.setSound(prefs.getBoolean("sound", Constants.SOUND));
        globalStore.setVibrate(prefs.getBoolean("vibrate", Constants.VIBRATE));
        globalStore.setAutoRemoveNotes(prefs.getBoolean("autoRemoveNotes", Constants.REMOVE_NOTES));
        globalStore.setNumbersHighlight(prefs.getBoolean("numbersHighlight", Constants.HIGHLIGHT_NUMBERS));
        globalStore.setRegionHighlight(prefs.getBoolean("regionHighlight", Constants.HIGHLIGHT_REGION));
        globalStore.setAdvanceNoteEnable(prefs.getBoolean("advanceNoteEnable", Constants.ADVANCE_NOTE));
        globalStore.setHighLightNotes(prefs.getBoolean("highlightNotes", Constants.HIGHLIGHT_NOTES));
        globalStore.setMistakeLimit(prefs.getInt("mistakeLimit", Constants.ALLOWED_MISTAKES));
        globalStore.setHintsCount(prefs.getInt("hintsCount", Constants.HINTS_PER_LEVEL));
        globalStore.setAdvanceNoteCount(prefs.getFloat("advanceNoteCount", 1f));
        globalStore.setDarkMode(prefs.getBoolean("darkMode", Constants.DARK_MODE));
    }

    public void reloadAfterRestart() {
        GlobalStore globalStore = GlobalStore.getInstance();
        this.gameId = globalStore.getId();
        this.timer = globalStore.getTimer();
        this.currentBoardState = globalStore.getCurrentBoardState();
        this.mistakes = globalStore.getMistakes();
        this.notes = globalStore.getNotes();
        this.isGameOver = false;
        this.prevSelectedNum = -1;
        this.currSelectedCell.setPos(-1, -1);
        this.undoStack.clear();
        countNumbers();
    }

    public void pushUndoSnapshot() {
        if (currentBoardState == null || notes == null) {
            return;
        }
        if (undoStack.size() >= MAX_UNDO_STEPS) {
            undoStack.removeLast();
        }
        undoStack.push(new MoveSnapshot(currentBoardState, notes, currSelectedCell.row, currSelectedCell.col));
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        MoveSnapshot snapshot = undoStack.pop();
        for (int i = 0; i < Constants.GRID_SIZE; i++) {
            System.arraycopy(snapshot.boardState[i], 0, currentBoardState[i], 0, Constants.GRID_SIZE);
            for (int j = 0; j < Constants.GRID_SIZE; j++) {
                System.arraycopy(snapshot.notes[i][j], 0, notes[i][j], 0, Constants.GRID_SIZE);
            }
        }
        currSelectedCell.setPos(snapshot.selectedRow, snapshot.selectedCol);
        prevSelectedNum = (snapshot.selectedRow >= 0 && snapshot.selectedCol >= 0
                && currentBoardState[snapshot.selectedRow][snapshot.selectedCol] != 0)
                ? currentBoardState[snapshot.selectedRow][snapshot.selectedCol]
                : -1;
        GlobalStore.getInstance().setCurrentBoardState(currentBoardState);
        GlobalStore.getInstance().setNotes(notes);
        countNumbers();
        return true;
    }

    public void countNumbers() {
        for (int i = 1; i <= Constants.GRID_SIZE; i++) {
            numberCounts.put(i, 0);
        }
        if (currentBoardState == null) {
            return;
        }
        for (int i = 0; i < Constants.GRID_SIZE; i++) {
            for (int j = 0; j < Constants.GRID_SIZE; j++) {
                int cellValue = currentBoardState[i][j];
                if (cellValue != 0) {
                    numberCounts.put(cellValue, numberCounts.getOrDefault(cellValue, 0) + 1);
                }
            }
        }
    }

    private static int[][] deepCopy2D(int[][] src) {
        int[][] copy = new int[src.length][];
        for (int i = 0; i < src.length; i++) {
            copy[i] = Arrays.copyOf(src[i], src[i].length);
        }
        return copy;
    }

    private static int[][][] deepCopy3D(int[][][] src) {
        int[][][] copy = new int[src.length][][];
        for (int i = 0; i < src.length; i++) {
            copy[i] = new int[src[i].length][];
            for (int j = 0; j < src[i].length; j++) {
                copy[i][j] = Arrays.copyOf(src[i][j], src[i][j].length);
            }
        }
        return copy;
    }

    public long getGameId() {
        return gameId;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public int getMistakes() {
        return mistakes;
    }

    public void setMistakes(int mistakes) {
        this.mistakes = mistakes;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public int getTimer() {
        return timer;
    }

    public void setTimer(int timer) {
        this.timer = timer;
    }

    public int getHintCount() {
        return hintCount;
    }

    public void setHintCount(int hintCount) {
        this.hintCount = hintCount;
    }

    public int getPrevSelectedNum() {
        return prevSelectedNum;
    }

    public void setPrevSelectedNum(int prevSelectedNum) {
        this.prevSelectedNum = prevSelectedNum;
    }

    public float getAdvanceNoteCount() {
        return advanceNoteCount;
    }

    public void setAdvanceNoteCount(float advanceNoteCount) {
        this.advanceNoteCount = advanceNoteCount;
    }

    public String getDifficultyName() {
        return difficultyName;
    }

    public int[][] getAnswer() {
        return answer;
    }

    public int[][] getQuestion() {
        return question;
    }

    public int[][] getCurrentBoardState() {
        return currentBoardState;
    }

    public int[][][] getNotes() {
        return notes;
    }

    public Pos getCurrSelectedCell() {
        return currSelectedCell;
    }

    public Map<Integer, Integer> getNumberCounts() {
        return numberCounts;
    }

    public boolean isPopupOpened() {
        return isPopupOpened;
    }

    public void setPopupOpened(boolean popupOpened) {
        isPopupOpened = popupOpened;
    }

    public boolean isNotesEnabled() {
        return isNotesEnabled;
    }

    public void setNotesEnabled(boolean notesEnabled) {
        isNotesEnabled = notesEnabled;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public void setGameOver(boolean gameOver) {
        isGameOver = gameOver;
    }
}
