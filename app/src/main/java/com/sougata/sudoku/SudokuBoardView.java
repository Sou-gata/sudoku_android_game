package com.sougata.sudoku;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.sougata.Constants;
import com.sougata.GlobalStore;

/**
 * Custom Canvas view that renders the 9x9 Sudoku grid, numbers, notes, and highlights
 * without nested ViewGroup hierarchies.
 */
public class SudokuBoardView extends View {

    public interface OnCellClickListener {
        void onCellClicked(int row, int col);
    }

    private final Paint cellBgPaint = new Paint();
    private final Paint selectedCellPaint = new Paint();
    private final Paint highlightRegionPaint = new Paint();
    private final Paint highlightNumberPaint = new Paint();
    private final Paint noteHighlightBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint thinLinePaint = new Paint();
    private final Paint thickLinePaint = new Paint();

    private final Paint clueTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint userTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wrongTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint noteTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint noteHighlightTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF noteBgRect = new RectF();

    private int[][] question;
    private int[][] currentBoardState;
    private int[][] answer;
    private int[][][] notes;

    private int selectedRow = -1;
    private int selectedCol = -1;
    private boolean boardHidden = false;

    private boolean highlightNumbers = true;
    private boolean highlightRegion = true;
    private boolean highlightNotes = true;

    private OnCellClickListener onCellClickListener;

    public SudokuBoardView(Context context) {
        super(context);
        init(context);
    }

    public SudokuBoardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SudokuBoardView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        cellBgPaint.setStyle(Paint.Style.FILL);
        selectedCellPaint.setStyle(Paint.Style.FILL);
        highlightRegionPaint.setStyle(Paint.Style.FILL);
        highlightNumberPaint.setStyle(Paint.Style.FILL);
        noteHighlightBgPaint.setStyle(Paint.Style.FILL);

        thinLinePaint.setStyle(Paint.Style.STROKE);
        thickLinePaint.setStyle(Paint.Style.STROKE);

        clueTextPaint.setTextAlign(Paint.Align.CENTER);
        userTextPaint.setTextAlign(Paint.Align.CENTER);
        wrongTextPaint.setTextAlign(Paint.Align.CENTER);
        noteTextPaint.setTextAlign(Paint.Align.CENTER);
        noteHighlightTextPaint.setTextAlign(Paint.Align.CENTER);

        refreshThemeColors(context);
    }

    /**
     * Resolves all theme colors once so onDraw performs zero color parsing or allocations.
     */
    public void refreshThemeColors(Context context) {
        boolean isDarkMode = GlobalStore.getInstance().isDarkMode();
        cellBgPaint.setColor(ContextCompat.getColor(context, R.color.cell_bg));
        selectedCellPaint.setColor(ContextCompat.getColor(context, R.color.selected_cell_bg));
        highlightRegionPaint.setColor(ContextCompat.getColor(context, R.color.highlight_cell_bg));
        highlightNumberPaint.setColor(ContextCompat.getColor(context, R.color.highlight_number_bg));
        noteHighlightBgPaint.setColor(ContextCompat.getColor(context, R.color.colorPrimary));

        thinLinePaint.setColor(ContextCompat.getColor(context, R.color.cell_border));
        thickLinePaint.setColor(ContextCompat.getColor(context, isDarkMode ? R.color.cell_border : R.color.black));

        clueTextPaint.setColor(ContextCompat.getColor(context, R.color.boardText));
        userTextPaint.setColor(ContextCompat.getColor(context, R.color.colorPrimary));
        wrongTextPaint.setColor(ContextCompat.getColor(context, R.color.danger));
        noteTextPaint.setColor(ContextCompat.getColor(context, R.color.gray));
        noteHighlightTextPaint.setColor(ContextCompat.getColor(context, R.color.fill_btn_text));
        invalidate();
    }

    public void setBoardData(int[][] question, int[][] currentBoardState, int[][] answer, int[][][] notes) {
        this.question = question;
        this.currentBoardState = currentBoardState;
        this.answer = answer;
        this.notes = notes;
        invalidate();
    }

    public void setHighlightSettings(boolean highlightNumbers, boolean highlightRegion, boolean highlightNotes) {
        this.highlightNumbers = highlightNumbers;
        this.highlightRegion = highlightRegion;
        this.highlightNotes = highlightNotes;
        invalidate();
    }

    public void setSelectedCell(int row, int col) {
        this.selectedRow = row;
        this.selectedCol = col;
        invalidate();
    }

    public void setBoardHidden(boolean hidden) {
        this.boardHidden = hidden;
        invalidate();
    }

    public void setOnCellClickListener(OnCellClickListener listener) {
        this.onCellClickListener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        setMeasuredDimension(width, width);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled() || boardHidden) {
            return super.onTouchEvent(event);
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            float cellSize = getWidth() / (float) Constants.GRID_SIZE;
            if (cellSize > 0) {
                int col = (int) (event.getX() / cellSize);
                int row = (int) (event.getY() / cellSize);
                if (row >= 0 && row < Constants.GRID_SIZE && col >= 0 && col < Constants.GRID_SIZE) {
                    if (onCellClickListener != null) {
                        onCellClickListener.onCellClicked(row, col);
                    }
                    performClick();
                    return true;
                }
            }
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        float cellSize = width / (float) Constants.GRID_SIZE;
        float density = getResources().getDisplayMetrics().density;
        thinLinePaint.setStrokeWidth(Math.max(1f, density * 0.75f));
        thickLinePaint.setStrokeWidth(Math.max(2f, density * 2f));

        float mainTextSize = cellSize * 0.56f;
        clueTextPaint.setTextSize(mainTextSize);
        userTextPaint.setTextSize(mainTextSize);
        wrongTextPaint.setTextSize(mainTextSize);

        float noteTextSize = cellSize * 0.24f;
        noteTextPaint.setTextSize(noteTextSize);
        noteHighlightTextPaint.setTextSize(noteTextSize);

        Paint.FontMetrics mainFm = clueTextPaint.getFontMetrics();
        float mainTextOffset = -(mainFm.ascent + mainFm.descent) / 2f;

        Paint.FontMetrics noteFm = noteTextPaint.getFontMetrics();
        float noteTextOffset = -(noteFm.ascent + noteFm.descent) / 2f;

        int selectedNum = 0;
        if (!boardHidden && currentBoardState != null && selectedRow >= 0 && selectedCol >= 0) {
            selectedNum = currentBoardState[selectedRow][selectedCol];
        }
        int selectedBoxRow = selectedRow >= 0 ? selectedRow / Constants.BOX_SIZE : -1;
        int selectedBoxCol = selectedCol >= 0 ? selectedCol / Constants.BOX_SIZE : -1;

        for (int row = 0; row < Constants.GRID_SIZE; row++) {
            float top = row * cellSize;
            float bottom = top + cellSize;
            int currBoxRow = row / Constants.BOX_SIZE;

            for (int col = 0; col < Constants.GRID_SIZE; col++) {
                float left = col * cellSize;
                float right = left + cellSize;
                int currBoxCol = col / Constants.BOX_SIZE;

                Paint bgPaint = cellBgPaint;
                if (!boardHidden && selectedRow >= 0 && selectedCol >= 0) {
                    if (row == selectedRow && col == selectedCol) {
                        bgPaint = selectedCellPaint;
                    } else if (highlightNumbers && selectedNum != 0 && currentBoardState != null
                            && currentBoardState[row][col] == selectedNum) {
                        bgPaint = highlightNumberPaint;
                    } else if (highlightRegion && (row == selectedRow || col == selectedCol
                            || (currBoxRow == selectedBoxRow && currBoxCol == selectedBoxCol))) {
                        bgPaint = highlightRegionPaint;
                    }
                }
                canvas.drawRect(left, top, right, bottom, bgPaint);

                if (boardHidden || currentBoardState == null) {
                    continue;
                }

                int value = currentBoardState[row][col];
                if (value != 0) {
                    Paint textPaint;
                    if (question != null && question[row][col] != 0) {
                        textPaint = clueTextPaint;
                    } else if (answer != null && value != answer[row][col]) {
                        textPaint = wrongTextPaint;
                    } else {
                        textPaint = userTextPaint;
                    }
                    canvas.drawText(String.valueOf(value), left + cellSize / 2f, top + cellSize / 2f + mainTextOffset, textPaint);
                } else if (notes != null) {
                    float noteCellSize = cellSize / Constants.BOX_SIZE;
                    float padding = noteCellSize * 0.1f;
                    for (int k = 0; k < Constants.GRID_SIZE; k++) {
                        if (notes[row][col][k] == 0) {
                            continue;
                        }
                        int noteRow = k / Constants.BOX_SIZE;
                        int noteCol = k % Constants.BOX_SIZE;
                        float nLeft = left + noteCol * noteCellSize;
                        float nTop = top + noteRow * noteCellSize;
                        float nCenterX = nLeft + noteCellSize / 2f;
                        float nCenterY = nTop + noteCellSize / 2f;

                        boolean isNoteHighlighted = highlightNotes && selectedNum != 0
                                && (k + 1) == selectedNum
                                && (question == null || question[row][col] == 0);
                        if (isNoteHighlighted) {
                            noteBgRect.set(nLeft + padding, nTop + padding, nLeft + noteCellSize - padding, nTop + noteCellSize - padding);
                            canvas.drawRoundRect(noteBgRect, padding * 2f, padding * 2f, noteHighlightBgPaint);
                            canvas.drawText(String.valueOf(k + 1), nCenterX, nCenterY + noteTextOffset, noteHighlightTextPaint);
                        } else {
                            canvas.drawText(String.valueOf(k + 1), nCenterX, nCenterY + noteTextOffset, noteTextPaint);
                        }
                    }
                }
            }
        }

        // Draw thin inner grid lines
        for (int i = 1; i < Constants.GRID_SIZE; i++) {
            if (i % Constants.BOX_SIZE == 0) {
                continue;
            }
            float pos = i * cellSize;
            canvas.drawLine(pos, 0, pos, height, thinLinePaint);
            canvas.drawLine(0, pos, width, pos, thinLinePaint);
        }

        // Draw thick 3x3 box dividers and outer border
        for (int i = 0; i <= Constants.GRID_SIZE; i += Constants.BOX_SIZE) {
            float pos = i * cellSize;
            if (i == 0) {
                pos = thickLinePaint.getStrokeWidth() / 2f;
            } else if (i == Constants.GRID_SIZE) {
                pos = width - thickLinePaint.getStrokeWidth() / 2f;
            }
            canvas.drawLine(pos, 0, pos, height, thickLinePaint);
            canvas.drawLine(0, pos, width, pos, thickLinePaint);
        }
    }
}
