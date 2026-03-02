package com.viruskiller.game.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.viruskiller.game.R

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        val prefs = getSharedPreferences("game", MODE_PRIVATE)
        findViewById<TextView>(R.id.levelText).text = "最高关卡: ${prefs.getInt("level", 1)}"
        findViewById<TextView>(R.id.scoreText).text = "最高分: ${prefs.getInt("score", 0)}"
        
        findViewById<Button>(R.id.startBtn).setOnClickListener {
            startActivity(Intent(this, GameActivity::class.java).putExtra("level", prefs.getInt("level", 1)))
        }
        findViewById<Button>(R.id.endlessBtn).setOnClickListener {
            startActivity(Intent(this, GameActivity::class.java).putExtra("level", 0))
        }
    }
    
    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences("game", MODE_PRIVATE)
        findViewById<TextView>(R.id.levelText).text = "最高关卡: ${prefs.getInt("level", 1)}"
        findViewById<TextView>(R.id.scoreText).text = "最高分: ${prefs.getInt("score", 0)}"
    }
}
