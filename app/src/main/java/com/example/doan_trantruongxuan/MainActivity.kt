package com.example.doan_trantruongxuan

import android.animation.LayoutTransition
import android.content.Intent
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var views: List<View>

    // P1
    private lateinit var txtP1Vertical: TextView
    private lateinit var txtP1Horizontal: TextView

    // P2
    private lateinit var txtP2Vertical: TextView
    private lateinit var txtP2Horizontal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Root animation
        val root = findViewById<LinearLayout>(R.id.rootLayout)
        root.layoutTransition = LayoutTransition()

        // P1 text
        txtP1Vertical = findViewById(R.id.txtVertical)
        txtP1Horizontal = findViewById(R.id.txtHorizontal)

        // P2 text
        txtP2Vertical = findViewById(R.id.txtEatingVertical)
        txtP2Horizontal = findViewById(R.id.txtEatingHorizontal)

        // Views
        views = listOf(
            findViewById(R.id.p1),
            findViewById(R.id.p2),
            findViewById(R.id.p3),
            findViewById(R.id.p4)
        )

        // Gesture + zoom
        views.forEach { view ->

            val detector = GestureDetector(
                this,
                object : GestureDetector.SimpleOnGestureListener() {

                    override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                        expand(view)
                        return true
                    }

                    override fun onDoubleTap(e: MotionEvent): Boolean {
                        when (view.id) {
                            R.id.p1 -> {
                                startActivity(
                                    Intent(this@MainActivity, NoteActivity::class.java)
                                )
                            }
                            R.id.p2 -> {
                                startActivity(
                                    Intent(this@MainActivity, EatActivity::class.java)
                                )
                            }
                        }
                        return true
                    }
                }
            )

            view.setOnTouchListener { v, event ->

                // Zoom effect
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        v.animate().scaleX(1.06f).scaleY(1.06f).setDuration(120).start()
                    }
                    MotionEvent.ACTION_UP,
                    MotionEvent.ACTION_CANCEL -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                    }
                }

                detector.onTouchEvent(event)
                true
            }
        }
    }

    // Expand logic
    private fun expand(selected: View) {
        views.forEach { view ->
            val params = view.layoutParams as LinearLayout.LayoutParams

            if (view == selected) {
                params.weight = 7f
                showHorizontal(view.id)
            } else {
                params.weight = 1f
                showVertical(view.id)
            }

            view.layoutParams = params
        }
    }

    // ===== TEXT CONTROL =====

    private fun showHorizontal(id: Int) {
        when (id) {
            R.id.p1 -> {
                txtP1Vertical.visibility = View.GONE
                txtP1Horizontal.visibility = View.VISIBLE
            }
            R.id.p2 -> {
                txtP2Vertical.visibility = View.GONE
                txtP2Horizontal.visibility = View.VISIBLE
            }
        }
    }

    private fun showVertical(id: Int) {
        when (id) {
            R.id.p1 -> {
                txtP1Vertical.visibility = View.VISIBLE
                txtP1Horizontal.visibility = View.GONE
            }
            R.id.p2 -> {
                txtP2Vertical.visibility = View.VISIBLE
                txtP2Horizontal.visibility = View.GONE
            }
        }
    }
}
