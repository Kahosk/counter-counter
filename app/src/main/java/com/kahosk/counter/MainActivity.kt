package com.kahosk.counter

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.kahosk.counter.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    val start_life = 20
    var player1_life = 20
    var player2_life = 20
    var player1_rotation = 0F
    var player2_rotation = 0F

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState != null) {
            player1_life = savedInstanceState.getInt("player1")
            player2_life = savedInstanceState.getInt("player2")
            player1_rotation = savedInstanceState.getFloat("player1_rotation")
            player2_rotation = savedInstanceState.getFloat("player2_rotation")
        }
        setInitials()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.restart -> restart(20)
            R.id.restart_commander -> restart(30)
            R.id.restart_multi -> restart(40)
            R.id.rotate1 -> setRotation1(if (player1_rotation == 0F) 180F else 0F)
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("player1", player1_life)
        outState.putInt("player2", player2_life)
        outState.putFloat("player1_rotation", player1_rotation)
        outState.putFloat("player2_rotation", player2_rotation)
    }

    private fun setInitials() {
        binding.player1.text = player1_life.toString()
        binding.player2.text = player2_life.toString()
        setRotation1(0F)
        setRotation2(0F)
        updateProgress()
        setOnHoldButtons()
        setTextTouch()
        setCentralMenu()
    }

    fun setCentralMenu() {
        binding.fabOptions?.let { fab ->
            fab.setButtonsMenu(R.menu.menu_main)
            fab.setOnClickListener { v ->
                when (v.id) {
                    R.id.restart -> restart(20)
                    R.id.restart_commander -> restart(30)
                    R.id.restart_multi -> restart(40)
                    R.id.rotate1 -> setRotation1(if (player1_rotation == 0F) 180F else 0F)
                }
            }
        }
    }

    private fun updateProgress(p1: Int = player1_life, p2: Int = player2_life) {
        val total_life = p1 + p2
        binding.battleBar.max = total_life
        binding.battleBar.progress = p1
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            binding.battleBar.progressTintList = ColorStateList.valueOf(Color.BLUE)
            binding.battleBar.progressBackgroundTintList = ColorStateList.valueOf(Color.RED)
        }
    }

    private fun setOnHoldButtons() {
        binding.btnPlus1.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                val actual_life =
                    player1_life + 1 + ((event.eventTime - event.downTime) / 250).toInt()
                binding.player1.text = actual_life.toString()
                if (event.action == MotionEvent.ACTION_UP) {
                    player1_life = actual_life
                    updateProgress()
                    return true
                }
                updateProgress(p1 = actual_life)
                return false
            }
        })

        binding.btnPlus2.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                val actual_life =
                    player2_life + 1 + ((event.eventTime - event.downTime) / 250).toInt()
                binding.player2.text = actual_life.toString()
                if (event.action == MotionEvent.ACTION_UP) {
                    player2_life = actual_life
                    updateProgress()
                    return true
                }
                updateProgress(p2 = actual_life)
                return false
            }
        })

        binding.btnMinus1.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                val actual_life =
                    player1_life - 1 - ((event.eventTime - event.downTime) / 250).toInt()
                binding.player1.text = actual_life.toString()
                if (event.action == MotionEvent.ACTION_UP) {
                    player1_life = actual_life
                    updateProgress()
                    return true
                }
                updateProgress(p1 = actual_life)
                return false
            }
        })

        binding.btnMinus2.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                val actual_life =
                    player2_life - 1 - ((event.eventTime - event.downTime) / 250).toInt()
                binding.player2.text = actual_life.toString()
                if (event.action == MotionEvent.ACTION_UP) {
                    player2_life = actual_life
                    updateProgress()
                    return true
                }
                updateProgress(p2 = actual_life)
                return false
            }
        })
    }

    private fun setRotation1(rotation: Float = player1_rotation): Boolean {
        player1_rotation = rotation
        binding.buttonLayout1.rotation = player1_rotation
        binding.player1.rotation = player1_rotation
        return true
    }

    private fun setRotation2(rotation: Float = player2_rotation): Boolean {
        player2_rotation = rotation
        binding.buttonLayout2.rotation = player2_rotation
        binding.player2.rotation = player2_rotation
        return true
    }

    private fun restart(life: Int): Boolean {
        player1_life = life
        binding.player1.text = player1_life.toString()
        player2_life = life
        binding.player2.text = player2_life.toString()
        updateProgress()
        return true
    }

    private fun setTextTouch() {
        binding.player1.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                val actual_life = if (event.getAxisValue(MotionEvent.AXIS_Y) < binding.player1.height / 2) {
                    player1_life + 1 + ((event.eventTime - event.downTime) / 250).toInt()
                } else {
                    player1_life - 1 - ((event.eventTime - event.downTime) / 250).toInt()
                }
                binding.player1.text = actual_life.toString()
                if (event.action == MotionEvent.ACTION_UP) {
                    player1_life = actual_life
                    updateProgress()
                    return true
                }
                updateProgress(p1 = actual_life)
                return false
            }
        })

        binding.player2.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                val actual_life = if (event.getAxisValue(MotionEvent.AXIS_Y) < binding.player2.height / 2) {
                    player2_life + 1 + ((event.eventTime - event.downTime) / 250).toInt()
                } else {
                    player2_life - 1 - ((event.eventTime - event.downTime) / 250).toInt()
                }
                binding.player2.text = actual_life.toString()
                if (event.action == MotionEvent.ACTION_UP) {
                    player2_life = actual_life
                    updateProgress()
                    return true
                }
                updateProgress(p2 = actual_life)
                return false
            }
        })
    }
}
