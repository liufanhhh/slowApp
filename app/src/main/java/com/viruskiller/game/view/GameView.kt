package com.viruskiller.game.view

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.viruskiller.game.model.Capsule
import com.viruskiller.game.model.Cell
import com.viruskiller.game.model.CellType

class GameView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private var cols = 8
    private var rows = 16
    private var cellSize = 0f
    private var offsetX = 0f
    private var offsetY = 0f
    
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { 
        color = Color.parseColor("#E0E0E0"); style = Paint.Style.STROKE; strokeWidth = 1f 
    }
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { 
        color = Color.WHITE; style = Paint.Style.FILL 
    }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    private val colors = listOf(
        Color.parseColor("#FF4136"), Color.parseColor("#FF851B"), Color.parseColor("#FFDC00"),
        Color.parseColor("#2ECC40"), Color.parseColor("#00CED1"), Color.parseColor("#0074D9"),
        Color.parseColor("#B10DC9"), Color.parseColor("#F012BE")
    )
    
    private var grid: Array<Array<Cell>>? = null
    private var capsule: Capsule? = null
    
    fun setSize(cols: Int, rows: Int) { this.cols = cols; this.rows = rows; requestLayout(); invalidate() }
    fun setData(grid: Array<Array<Cell>>, capsule: Capsule?) { this.grid = grid; this.capsule = capsule; invalidate() }
    
    override fun onMeasure(wSpec: Int, hSpec: Int) {
        val w = MeasureSpec.getSize(wSpec)
        val h = MeasureSpec.getSize(hSpec)
        cellSize = minOf(w.toFloat() / cols, h.toFloat() / rows)
        offsetX = (w - cellSize * cols) / 2f
        offsetY = (h - cellSize * rows) / 2f
        setMeasuredDimension(w, h)
    }
    
    override fun onDraw(canvas: Canvas) {
        canvas.drawRect(offsetX, offsetY, offsetX + cellSize * cols, offsetY + cellSize * rows, bgPaint)
        for (c in 0..cols) canvas.drawLine(offsetX + c * cellSize, offsetY, offsetX + c * cellSize, offsetY + cellSize * rows, gridPaint)
        for (r in 0..rows) canvas.drawLine(offsetX, offsetY + r * cellSize, offsetX + cellSize * cols, offsetY + r * cellSize, gridPaint)
        
        grid?.forEachIndexed { r, row ->
            row.forEachIndexed { c, cell ->
                if (!cell.isEmpty()) {
                    if (cell.isVirus()) drawVirus(canvas, r, c, cell.colorIndex)
                    else drawCapsule(canvas, r, c, cell.colorIndex)
                }
            }
        }
        capsule?.let { cap ->
            val (p1, p2) = cap.getPositions()
            drawCapsule(canvas, p1.first, p1.second, cap.color1)
            drawCapsule(canvas, p2.first, p2.second, cap.color2)
        }
    }
    
    private fun drawVirus(canvas: Canvas, r: Int, c: Int, color: Int) {
        val cx = offsetX + c * cellSize + cellSize / 2
        val cy = offsetY + r * cellSize + cellSize / 2
        val radius = cellSize * 0.4f
        paint.color = colors.getOrElse(color) { Color.RED }
        paint.style = Paint.Style.FILL
        canvas.drawCircle(cx, cy, radius, paint)
        // Spikes
        val sr = radius * 0.3f; val sd = radius * 0.85f
        canvas.drawCircle(cx, cy - sd, sr, paint)
        canvas.drawCircle(cx - sd * 0.866f, cy + sd * 0.5f, sr, paint)
        canvas.drawCircle(cx + sd * 0.866f, cy + sd * 0.5f, sr, paint)
        // Eyes
        paint.color = Color.WHITE
        canvas.drawCircle(cx - radius * 0.25f, cy - radius * 0.1f, radius * 0.15f, paint)
        canvas.drawCircle(cx + radius * 0.25f, cy - radius * 0.1f, radius * 0.15f, paint)
    }
    
    private fun drawCapsule(canvas: Canvas, r: Int, c: Int, color: Int) {
        val left = offsetX + c * cellSize + cellSize * 0.05f
        val top = offsetY + r * cellSize + cellSize * 0.05f
        val right = left + cellSize * 0.9f
        val bottom = top + cellSize * 0.9f
        paint.color = colors.getOrElse(color) { Color.BLUE }
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(left, top, right, bottom, cellSize * 0.25f, cellSize * 0.25f, paint)
        // Highlight
        paint.color = Color.argb(60, 255, 255, 255)
        canvas.drawRoundRect(left + cellSize * 0.1f, top + cellSize * 0.1f,
            left + cellSize * 0.5f, top + cellSize * 0.35f, cellSize * 0.1f, cellSize * 0.1f, paint)
    }
    
    fun getCellSize() = cellSize
}
