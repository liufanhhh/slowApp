package com.viruskiller.game.ui

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.viruskiller.game.engine.GameEngine
import com.viruskiller.game.model.LevelConfig
import com.viruskiller.game.view.GameView

class GameActivity : AppCompatActivity() {
    private lateinit var engine: GameEngine
    private lateinit var gameView: GameView
    private lateinit var config: LevelConfig
    private val handler = Handler(Looper.getMainLooper())
    private var running = true
    private var level = 1
    private var virusTextView: TextView? = null
    private var scoreTextView: TextView? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        level = intent.getIntExtra("level", 1)
        config = if (level == 0) LevelConfig.get(1) else LevelConfig.get(level)
        engine = GameEngine(config)
        
        setContentView(createUI())
        setupEngine()
        startLoop()
    }
    
    private fun createUI(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F5F5F5"))
            
            // Status bar
            addView(LinearLayout(context).apply {
                setBackgroundColor(Color.parseColor("#2196F3"))
                setPadding(16, 16, 16, 16)
                addView(TextView(context).apply { 
                    text = "关卡 ${if(level==0) "无尽" else level}"
                    setTextColor(Color.WHITE); textSize = 18f; layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                })
                addView(TextView(context).apply { 
                    virusTextView = this; setTextColor(Color.WHITE); textSize = 18f; gravity = Gravity.CENTER
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1.5f)
                })
                addView(TextView(context).apply { 
                    scoreTextView = this; setTextColor(Color.WHITE); textSize = 18f; gravity = Gravity.END
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                })
            }, LinearLayout.LayoutParams(-1, -2))
            
            // Game area
            addView(FrameLayout(context).apply {
                gameView = GameView(context).apply { 
                    setSize(config.cols, config.rows)
                    setBackgroundColor(Color.WHITE)
                }
                addView(gameView, FrameLayout.LayoutParams(-1, -1).apply { gravity = Gravity.CENTER })
            }, LinearLayout.LayoutParams(-1, 0, 1f))
            
            // Controls
            addView(LinearLayout(context).apply {
                setBackgroundColor(Color.WHITE)
                setPadding(16, 16, 16, 16)
                gravity = Gravity.CENTER
                addView(Button(context).apply { 
                    text = "◀"; textSize = 24f; setOnClickListener { engine.move(-1); update() }
                })
                addView(Button(context).apply { 
                    text = "↻"; textSize = 24f; setOnClickListener { engine.rotate(); update() }
                })
                addView(Button(context).apply { 
                    text = "▼"; textSize = 24f; setOnClickListener { engine.hardDrop(); update() }
                })
                addView(Button(context).apply { 
                    text = "▶"; textSize = 24f; setOnClickListener { engine.move(1); update() }
                })
            }, LinearLayout.LayoutParams(-1, -2))
        }
    }
    
    private fun setupEngine() {
        engine.onScoreChange = { scoreTextView?.text = "得分: $it" }
        engine.onVirusChange = { virusTextView?.text = "病毒: $it" }
        engine.onGameOver = { 
            running = false
            saveProgress()
            AlertDialog.Builder(this).setTitle("游戏结束")
                .setMessage("得分: ${engine.getScore()}")
                .setPositiveButton("重玩") { _, _ -> engine.reset(); running = true; startLoop() }
                .setNegativeButton("返回") { _, _ -> finish() }
                .setCancelable(false).show()
        }
        engine.onVictory = {
            running = false
            saveProgress()
            val prefs = getSharedPreferences("game", MODE_PRIVATE)
            prefs.edit().putInt("level", (level + 1).coerceAtMost(10)).apply()
            AlertDialog.Builder(this).setTitle("胜利!")
                .setMessage("关卡 $level 完成!\n得分: ${engine.getScore()}")
                .setPositiveButton("下一关") { _, _ -> 
                    startActivity(intent.putExtra("level", level + 1))
                    finish()
                }
                .setNegativeButton("返回") { _, _ -> finish() }
                .setCancelable(false).show()
        }
    }
    
    private fun saveProgress() {
        val prefs = getSharedPreferences("game", MODE_PRIVATE)
        if (engine.getScore() > prefs.getInt("score", 0)) {
            prefs.edit().putInt("score", engine.getScore()).apply()
        }
    }
    
    private fun startLoop() {
        handler.post(object : Runnable {
            override fun run() {
                if (running) { engine.fall(); update() }
                handler.postDelayed(this, config.fallSpeed)
            }
        })
    }
    
    private fun update() {
        gameView.setData(engine.getGrid(), engine.getCapsule())
        gameView.invalidate()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        running = false
        handler.removeCallbacksAndMessages(null)
    }
}
